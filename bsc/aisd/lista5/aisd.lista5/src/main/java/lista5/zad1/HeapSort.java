package lista5.zad1;

import lista5.zad2.Heap;
import lista5.zad2.ListHeap;

import java.util.List;

public class HeapSort<T extends Comparable<T>> {
    public List<T> sort(List<T> list) {
        Heap<T> heap = new ListHeap<>();

        heap.buildHeap(list);

        return heap.sortedList();
    }
}
