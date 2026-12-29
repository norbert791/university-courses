package norbert.aisd.lista4;

public class MyInteger implements Comparable<MyInteger>{
    private Integer integer;
    private static long numberOfComparisons = 0;

    public static void clear() {
        numberOfComparisons = 0;
    }

    public static long getComps() {
        return numberOfComparisons;
    }

    public MyInteger(Integer integer) {
        this.integer = integer;
    }

    public void setInteger(Integer integer) {
        this.integer = integer;
    }

    @Override
    public int compareTo(MyInteger myInteger) {
        numberOfComparisons++;
        return integer.compareTo(myInteger.integer);
    }
}
