package norbert.zad2.ts;

import javax.swing.plaf.nimbus.State;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class EthernetBusV2 {
    private List<EthernetDevice> devices;
    private int busLength = 5;
    private final int[] signalArray;
    private Collection<NetPackage> flowingPackages = new ArrayList<>();
    private int speed = 1;
    private final Random random = new Random();
    private int conflict = 0;
    private int pause = 0;
    private State state = State.NORMAL;

    public EthernetBusV2(List<EthernetDevice> devices, int busLength, int speed) {
        this.devices = devices;
        this.busLength = busLength;
        this.speed = speed;
        signalArray = new int[busLength * devices.size() + 1];
        Arrays.fill(signalArray, 0);
    }

    public List<EthernetDevice> getDevices() {
        return devices;
    }

    public void setDevices(List<EthernetDevice> devices) {
        this.devices = devices;
    }

    public int getBusLength() {
        return busLength;
    }

    public void setBusLength(int busLength) {
        this.busLength = busLength;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public Random getRandom() {
        return random;
    }

    public int getPause() {
        return pause;
    }

    public void setPause(int pause) {
        this.pause = pause;
    }

    void update(int repeats) {
        for (EthernetDevice device : devices) {
            if (device.isJammed()) {
                continue;
            }
            if (device.getState() == EthernetDevice.DeviceState.RESOLVING) {
                if (device.getResolveDelay() > 0) {
                    device.setResolveDelay(device.getResolveDelay() - 1);
                }
                else {
                    flowingPackages.add(
                            new NetPackage(NetPackage.Direction.MID,
                                    device.getId(),
                                    device.getPort()));
                    device.setSending(device.getSending() - 1);
                }
                if (device.getSending() == 0) {
                    device.setState(EthernetDevice.DeviceState.JAMMED);
                    conflict--;
                    if (conflict == 0) {
                        for (EthernetDevice dev : devices) {
                            dev.setState(EthernetDevice.DeviceState.IDLE);
                            dev.setResolveDelay(0);
                            dev.setJammed(false);
                        }
                        System.out.println("Resolved");
                    }
                }
            }
           else if (device.getSending() > 0 && device.getState() == EthernetDevice.DeviceState.SENDING) {
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.MID,
                                device.getId(),
                                device.getPort()));
                device.setSending(device.getSending() - 1);
                if (device.getSending() == 0) {
                    device.setState(EthernetDevice.DeviceState.IDLE);
                }
            }
            else if (device.getState() == EthernetDevice.DeviceState.JAMMING && device.getSending() > 0) {
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.MID,
                                -1,
                                device.getPort()));
                        device.setSending(device.getSending() - 1);
                        if (device.getSending() == 0) {
                            int temp = random.nextInt(1, signalArray.length) * devices.size();
                            device.setResolveDelay(temp);
                            device.setSending(device.getSignalLen());
                            device.setState(EthernetDevice.DeviceState.RESOLVING);
                        }
            }
            else if (device.getState() == EthernetDevice.DeviceState.IDLE
                    && signalArray[device.getPort()] == 0
                    && random.nextDouble() <= device.getSendProb()) {
                    device.setSending(device.getSignalLen());
                    device.setState(EthernetDevice.DeviceState.SENDING);
            }
            else if (device.getState() != EthernetDevice.DeviceState.JAMMING && signalArray[device.getPort()] == -1) {
                device.setState(EthernetDevice.DeviceState.JAMMED);
                device.setSending(0);
            }
        }
        boolean isConflict = propagatePackage(repeats);
        if (isConflict) {
            initializeConflict();
        }
    }

    private void initializeConflict() {
        System.out.println("Conflict!");
        flowingPackages.clear();
        conflict = 0;

        for (EthernetDevice dev : devices) {
            if (dev.getState() == EthernetDevice.DeviceState.SENDING || dev.getState() == EthernetDevice.DeviceState.RESOLVING) {
                dev.setState(EthernetDevice.DeviceState.JAMMING);
                dev.setSending(this.busLength * 2);
                conflict++;
            }
            else {
                dev.setJammed(true);
                dev.setSending(0);
            }
        }
    }

    boolean propagatePackage(int repeats) {
        boolean result = false;
        while (repeats > 0) {
            Collection<NetPackage> temp = new ArrayList<>(flowingPackages);
            for (NetPackage pck : flowingPackages) {
                if (pck.getDirection() == NetPackage.Direction.MID) {
                    temp.remove(pck);
                    temp.add(new NetPackage(NetPackage.Direction.LEFT, pck.getId(), pck.getIndex()));
                    temp.add(new NetPackage(NetPackage.Direction.RIGHT, pck.getId(), pck.getIndex()));
                }
                else if (pck.getDirection() == NetPackage.Direction.LEFT) {
                    if (pck.getIndex() == 0) {
                        temp.remove(pck);
                        signalArray[0] = 0;
                    }
                    else if (signalArray[pck.getIndex() - 1] > 0 && pck.getId() > 0 && signalArray[pck.getIndex()] != pck.getId()) {
                        result = true;
                    }
                    else {
                        pck.setIndex(pck.getIndex() - 1);
                    }
                }
                else if (pck.getDirection() == NetPackage.Direction.RIGHT) {
                    if (pck.getIndex() == signalArray.length - 1) {
                        temp.remove(pck);
                        signalArray[signalArray.length - 1] = 0;
                    }
                    else if (signalArray[pck.getIndex() + 1] > 0 &&  pck.getId() > 0 && signalArray[pck.getIndex()] != pck.getId()) {
                        result = true;
                    }
                    else {
                        pck.setIndex(pck.getIndex() + 1);
                    }
                }
                signalArray[pck.getIndex()] = pck.getId();
            }
            repeats--;
            flowingPackages = temp;
        }

        Arrays.fill(signalArray, 0);

        for (NetPackage pckg : flowingPackages) {
            signalArray[pckg.getIndex()] = pckg.getId();
        }
        return result;
    }

    void printArray() {
        for (int field : signalArray) {
            System.out.print(field);
            System.out.print("\t");
        }
        System.out.print("\n");
    }

    public void runSimulation(int duration, long suspension) {
        while (duration > 0) {
            update(1);
     //       System.out.println(flowingPackages.size());
            printArray();
            duration--;
            try {
                TimeUnit.MILLISECONDS.sleep(suspension);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private enum State {
        NORMAL,
        JAMMING,
        SILENCE,
        RESOLVING
    }

    public static void main(String[] args) {
        List<EthernetDevice> devices = new ArrayList<>();

        devices.add(new EthernetDevice(0.2, 1, 1, 15));
        devices.add(new EthernetDevice(0.2, 8, 2, 15));
        devices.add(new EthernetDevice(0.2, 14, 3, 15));

        EthernetBusV2 bus = new EthernetBusV2(devices, 5, 1);

        bus.runSimulation(1000, 50);
    }

}
