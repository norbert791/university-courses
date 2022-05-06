package norbert.zad2.ts;

public class EthernetDevice {
    private double sendProb;
    private int port;
    private int sending = 0;
    private int id;
    private int signalLen;
    private boolean jammed = false;
    private boolean inConflict = false;
    private int resolveDelay = 0;
    private DeviceState state = DeviceState.IDLE;

    public EthernetDevice(double sendProb, int port, int id, int signalLen) {
        this.sendProb = sendProb;
        this.port = port;
        this.id = id;
        this.signalLen = signalLen;
    }

    public DeviceState getState() {
        return state;
    }

    public void setState(DeviceState state) {
        this.state = state;
    }

    public double getSendProb() {
        return sendProb;
    }

    public void setSendProb(double sendProb) {
        this.sendProb = sendProb;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getSending() {
        return sending;
    }

    public void setSending(int sending) {
        this.sending = sending;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSignalLen() {
        return signalLen;
    }

    public void setSignalLen(int signalLen) {
        this.signalLen = signalLen;
    }

    public boolean isJammed() {
        return jammed;
    }

    public void setJammed(boolean jammed) {
        this.jammed = jammed;
    }

    public boolean isInConflict() {
        return inConflict;
    }

    public void setInConflict(boolean inConflict) {
        this.inConflict = inConflict;
    }

    public int getResolveDelay() {
        return resolveDelay;
    }

    public void setResolveDelay(int resolveDelay) {
        this.resolveDelay = resolveDelay;
    }

    public enum DeviceState {
        IDLE,
        SENDING,
        JAMMING,
        JAMMED,
        RESOLVING
    }

}
