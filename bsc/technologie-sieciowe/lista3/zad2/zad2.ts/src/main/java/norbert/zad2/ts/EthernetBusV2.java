package norbert.zad2.ts;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;

public class EthernetBusV2 {
    private List<EthernetDevice> devices;
    private int busLength = 5;
    private final int[] signalArray;
    private final Collection<NetPackage> flowingPackages = new ArrayList<>();
    private int speed = 1;
    private final Random random = new Random();
    private boolean conflict = false;
    private int pause = 0;
    private State state = State.NORMAL;

    public EthernetBusV2(List<EthernetDevice> devices, int busLength,
                         int[] signalArray, int speed, boolean conflict,
                         int pause, State state) {
        this.devices = devices;
        this.busLength = busLength;
        this.signalArray = signalArray;
        this.speed = speed;
        this.conflict = conflict;
        this.pause = pause;
        this.state = state;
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

    public boolean isConflict() {
        return conflict;
    }

    public void setConflict(boolean conflict) {
        this.conflict = conflict;
    }

    public int getPause() {
        return pause;
    }

    public void setPause(int pause) {
        this.pause = pause;
    }

    void update() {
        for (EthernetDevice device : devices) {
            if (device.getSending() > 0 && !device.isJammed()) {
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.LEFT,
                                device.getId(),
                                device.getPort()));
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.RIGHT,
                                device.getId(),
                                device.getPort()));
            }
            else if (device.isJammed() && device.getSending() > 0) {
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.LEFT,
                                -1,
                                device.getPort()));
                flowingPackages.add(
                        new NetPackage(NetPackage.Direction.RIGHT,
                                -1,
                                device.getPort()));
            }
        }
    }


    private enum State {
        NORMAL,
        JAMMING,
        SILENCE,
        RESOLVING
    }

}
