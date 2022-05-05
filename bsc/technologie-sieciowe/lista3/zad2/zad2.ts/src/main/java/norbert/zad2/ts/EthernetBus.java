package norbert.zad2.ts;

import javax.imageio.plugins.tiff.ExifTIFFTagSet;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class EthernetBus {
    private List<EthernetDevice> devices;
    private int busLength = 5;
    private final int[] signalArray;
    private int speed = 1;
    private final Random random = new Random();
    private boolean conflict = false;
    private STATE state = STATE.NORMAL;
    private int pause = 0;

    public EthernetBus(List<EthernetDevice> devices, int busLength, int speed) {
        this.devices = devices;
        this.busLength = busLength;
        this.speed = speed;
        this.signalArray = new int[busLength * devices.size() + 1];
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

    private void update() {
        if (state == STATE.NORMAL) {
            for (EthernetDevice device : devices) {
                if (signalArray[device.getPort()] == -1) {
                    device.setJammed(true);
                }
                if (signalArray[device.getPort()] == 0 && random.nextDouble() <= device.getSendProb()){
                    device.setSending(device.getSignalLen());
                }
            }
            for (int i = 0; i < speed; i++) {
                if (conflict) {
                    System.out.println("conflict");
                    resolveConflict();
                    break;
                }
                else {
                    for (EthernetDevice dev : devices) {
                        if (dev.getSending() > 0) {
                            dev.setSending(dev.getSending() - 1);
                            conflict = propagate(dev);
                        } else {
                            clearUp(dev, dev.getPort(), 0);
                        }
                    }
                }

            }
        }
        else if (state == STATE.JAMMING) {
            boolean sentJam = false;
            for (EthernetDevice device : devices) {
                if (device.isJammed()) {
                    continue;
                }
                else if(signalArray[device.getPort()] == -1 && !device.isInConflict()) {
                    device.setJammed(true);
                    device.setSending(0);
                }
            }
            for (int i = 0; i < speed; i++) {
                for (EthernetDevice dev : devices) {
                    if (dev.getSending() > 0) {
                        sendJam(dev.getPort(), 0);
                        dev.setSending(dev.getSending() - 1);
                        sentJam = true;
                    }
                }
            }
            if (!sentJam) {
                state = STATE.SILENCE;
                pause = signalArray.length;
            }
        }
        else if (state == STATE.SILENCE) {
            for (int i = 0; i < speed; i++) {
                for (EthernetDevice dev : devices) {
                    if (!dev.isJammed()) {
                        clearUp(dev, dev.getPort(), 0);
                    }
                    pause--;
                }
            }
            if (pause <= 0) {
                state = STATE.RESOLVING;
                pause = 0;
                for (EthernetDevice dev : devices) {
                    dev.setSending(0);
                    if(!dev.isInConflict()) {
                        continue;
                    }
                    int temp = random.nextInt(1, signalArray.length) * devices.size();
                    dev.setResolveDelay(temp);
                    pause += temp + dev.getSignalLen();
                }
            }
        }
        else if (state == STATE.RESOLVING) {

            if (pause <= 0) {
                state = STATE.NORMAL;
                for (EthernetDevice device : devices) {
                    device.setResolveDelay(0);
                    device.setJammed(false);
                    device.setInConflict(false);
                    conflict = false;
                    device.setSending(0);
                    pause = 0;
                }
                System.out.println("Resolved successfully");
            }
            for (EthernetDevice device : devices) {
                if (signalArray[device.getPort()] == 0 && device.getResolveDelay() == 0) {
                    device.setSending(device.getSignalLen());
                }
                device.setResolveDelay(device.getResolveDelay() - 1);
            }
            for (int i = 0; i < speed; i++) {
                if (conflict) {
                    System.out.println("conflict");
                    resolveConflict();
                    break;
                }
                else {
                    for (EthernetDevice dev : devices) {
                        if (dev.getSending() > 0) {
                            dev.setSending(dev.getSending() - 1);
                            conflict = propagate(dev);
                        } else {
                            clearUp(dev, dev.getPort(), 0);
                        }
                    }
                }
            }
        }
        pause--;
    }

    private void sendJam(int index, int direction) {
        if (index < 0 || index >= signalArray.length) {
            return;
        }
        if (signalArray[index] > -1) {
            signalArray[index] = -1;
        }
        else if (direction == 0) {
            sendJam(index - 1, -1);
            sendJam(index + 1, 1);
        }
        else if (direction == -1) {
            sendJam(index - 1, -1);
        }
        else if (direction == 1) {
            sendJam(index + 1, 1);
        }
    }

    private boolean propagate(EthernetDevice device) {
        boolean result = false;

        if (signalArray[device.getPort()] == -1) {
            device.setJammed(true);
            device.setSending(0);
            return false;
        }
        if (signalArray[device.getPort()] == 0) {
            signalArray[device.getPort()] = device.getId();
            return false;
        }
        if (signalArray[device.getPort()] != device.getId()) {
            return true;
        }
        else if (signalArray[device.getPort()] == device.getId()){
            boolean temp = propagateRight(device, device.getPort() + 1);
            result = propagateLeft(device, device.getPort() - 1);
            return result || temp;
        }
        return false;
    }

    private boolean propagateLeft(EthernetDevice device, int index) {
        if (index < 0) {
            return false;
        }
        else if (signalArray[index] == -1) {
            device.setJammed(true);
            device.setSending(0);
            return false;
        }
        else if (signalArray[index] == 0) {
            signalArray[index] = device.getId();
            return false;
        }
        else if (signalArray[index] == device.getId()) {
            return propagateLeft(device, index - 1);
        }
        else {
            return true;
        }
    }

    private boolean propagateRight(EthernetDevice device, int index) {
        if(index >= signalArray.length) {
            return false;
        }
        else if (signalArray[index] == -1) {
            device.setJammed(true);
            device.setSending(0);
            return false;
        }
        else if (signalArray[index] == 0) {
            signalArray[index] = device.getId();
            return false;
        }
        else if (signalArray[index] == device.getId()) {
            return propagateRight(device, index + 1);
        }
        else {
            return true;
        }
    }

    private void clearUp(EthernetDevice device, int index, int direction) {
        if (index >= signalArray.length || index < 0) {
            return;
        }
        else if (device.getId() == signalArray[index] || signalArray[index] == -1) {
                signalArray[index] = 0;
        }
        else {
            switch (direction) {
                case -1 -> clearUp(device, index - 1, -1);
                case 0 -> {
                    clearUp(device, index - 1, -1);
                    clearUp(device, index + 1, 1);
                }
                case 1 -> clearUp(device, index + 1, 1);
            }
        }
    }

    public void printState() {
        for (int field : signalArray) {
            System.out.print(field);
            System.out.print("\t");
        }
        System.out.print("\n");
    }

    public void runSimulation(int duration, long suspension) {
        while (duration > 0) {
            update();
            printState();
            duration--;
            try {
                TimeUnit.MILLISECONDS.sleep(suspension);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    void resolveConflict() {
        Map<Integer, EthernetDevice> signals = new HashMap<>();
        for (EthernetDevice key : devices) {
            signals.put(key.getId(), key);
        }
        for (int field : signalArray) {
            if (field > 0) {
                EthernetDevice temp = signals.get(field);
                temp.setInConflict(true);
                temp.setSending(signalArray.length);
            }

        }
        conflict = false;
        state = STATE.JAMMING;
    }

    private enum STATE {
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

        EthernetBus bus = new EthernetBus(devices, 5, 1);

        bus.runSimulation(100, 500);
    }
}
