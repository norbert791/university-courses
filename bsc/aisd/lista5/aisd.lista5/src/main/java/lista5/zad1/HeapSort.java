package lista5.zad1;

import lista5.zad2.Heap;
import lista5.zad2.ListHeap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeapSort<T extends Comparable<T>> {
    private long comparisons = 0;
    private long swaps = 0;
    public void clear() {
        comparisons = 0;
        swaps = 0;
    }

    public long getComparisons() {
        return comparisons;
    }

    public long getSwaps() {
        return swaps;
    }

    public List<T> sort(List<T> list) {
        Heap<T> heap = new ListHeap<>();

        heap.buildHeap(list);

        List<T> result = heap.sortedList();

        comparisons += heap.getComparisons();
        swaps += heap.getSwaps();

        return result;
    }

    public static void main(String[] args) {
        HeapSort<Integer> heapSort = new HeapSort<>();
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            list.add(i);
        }
        Collections.shuffle(list);

        list = heapSort.sort(list);

        for (int i = 0; i < list.size(); i++) {
            System.out.print(list.get(i) + " ");
        }
        System.out.print("\n");
    }
}
