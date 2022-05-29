package lista5.zad2;

import java.util.List;

public interface Heap <T extends Comparable<T>>{
    void insert(T element);
    T extractMax();

    void clearHeap();
    void clearStats();

    long getComparisons();
    long getSwaps();

    void buildHeap(List<T> list);
    List<T> sortedList();

}
