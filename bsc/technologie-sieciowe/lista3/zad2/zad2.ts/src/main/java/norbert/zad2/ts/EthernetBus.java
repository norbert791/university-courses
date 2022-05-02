package norbert.zad2.ts;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class EthernetBus {
    private List<EthernetDevice> devices;
    private int busLength = 5;
    private final int[] signalArray;
    private int speed = 1;
    private final Random random = new Random();
    private boolean conflict = false;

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
        for (EthernetDevice device : devices) {
            if (signalArray[device.getPort()] == 0 && random.nextDouble() <= device.getSendProb()){
                device.setSending(device.getSignalLen());
            }
        }
        for (int i = 0; i < speed; i++) {
            if (conflict) {
                System.out.println("conflict");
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

    private boolean propagate(EthernetDevice device) {
        boolean result = false;

        if (signalArray[device.getPort()] == 0) {
            signalArray[device.getPort()] = device.getId();
            return false;
        }
        if (signalArray[device.getPort()] != device.getId()) {
            return true;
        }
        else if (signalArray[device.getPort()] == device.getId()){
            boolean temp = propagateRight(device.getId(), device.getPort() + 1);
            result = propagateLeft(device.getId(), device.getPort() - 1);
            return result || temp;
        }
        return false;
    }

    private boolean propagateLeft(int deviceId, int index) {
        if (index < 0) {
            return false;
        }
        else if (signalArray[index] == 0) {
            signalArray[index] = deviceId;
            return false;
        }
        else if (signalArray[index] == deviceId) {
            return propagateLeft(deviceId, index - 1);
        }
        else {
            return true;
        }
    }

    private boolean propagateRight(int deviceId, int index) {
        if(index >= signalArray.length) {
            return false;
        }
        else if (signalArray[index] == 0) {
            signalArray[index] = deviceId;
            return false;
        }
        else if (signalArray[index] == deviceId) {
            return propagateRight(deviceId, index + 1);
        }
        else {
            return true;
        }
    }

    private void clearUp(EthernetDevice device, int index, int direction) {
        if (index >= signalArray.length || index < 0) {
            return;
        }
        else if (device.getId() == signalArray[index]) {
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
            System.out.print(" ");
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

    public static void main(String[] args) {
        List<EthernetDevice> devices = new ArrayList<>();

        devices.add(new EthernetDevice(0.3, 1, 1, 7));
        devices.add(new EthernetDevice(0.3, 8, 2, 7));

        EthernetBus bus = new EthernetBus(devices, 5, 1);

        bus.runSimulation(10, 500);
    }

    void resolveConflict() {
        //Simulating jamming

    }

}
