package norbert.zad2.ts;

public class NetPackage {
    private Direction direction = Direction.MID;
    private int id = -1;
    private int index = 0;

    public NetPackage(Direction direction, int id, int index) {
        this.direction = direction;
        this.id = id;
        this.index = index;
    }

    public enum Direction {
        LEFT,
        MID,
        RIGHT
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
