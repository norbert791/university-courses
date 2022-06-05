package lista5.zad2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ListHeap<T extends Comparable<T>> implements Heap<T> {

    private long comparisons = 0;
    private long swaps = 0;

    private List<ValueProxy> list = new ArrayList<>();

    @Override
    public long getSwaps() {
        return swaps;
    }

    @Override
    public void buildHeap(List<T> list) {
        Function<T, ValueProxy> transform = ValueProxy::new;
        this.list = list.stream().map(transform).collect(Collectors.toList());

        for (int i = list.size() / 2 - 1; i >= 0; i--) {
            heapify(i);
        }
    }

    @Override
    public List<T> sortedList() {
        Function<ValueProxy, T> transform = x -> x.value;
        List<T> temp = this.list.stream().map(transform).collect(Collectors.toList());
        List<T> result = new ArrayList<>();

        for (int i = temp.size() - 1; i > 1; i--) {
            Collections.swap(temp, i, 1);
            swaps += 2;
            result.add(temp.remove(temp.size() - 1));
        }

        Collections.reverse(result);
        return result;
    }

    @Override
    public long getComparisons() {
        return comparisons;
    }

    private class ValueProxy implements Comparable<T> {

        private final T value;

        public ValueProxy(T value) {
            this.value = value;
        }

        @Override
        public int compareTo(T t) {
            comparisons++;
            return value.compareTo(t);
        }

    }

    public void insert(T element) {
        int index = list.size();
        list.add(new ValueProxy(element));
        while (index > 0 && list.get(parent(index)).compareTo(element) < 0) {
            list.set(index, list.get(parent(index)));
            swaps += 1;
            index = parent(index);
        }
        list.set(index, new ValueProxy(element));
        swaps += 1;
    }

    public T extractMax() {
        if (list.isEmpty()) {
            return null;
        } else if (list.size() == 1) {
            return list.remove(0).value;
        }
        ValueProxy max = list.get(0);

        list.set(0, list.remove(list.size() - 1));
        swaps += 1;
        heapify(0);
        return max.value;
    }

    @Override
    public void clearHeap() {
        this.list.clear();
    }

    @Override
    public void clearStats() {
        comparisons = 0;
        swaps = 0;
    }

    private void heapify(int index) {
        int l = left(index);
        int r = right(index);
        int largest = 0;

        if (l < list.size() && list.get(l).compareTo(list.get(index).value) > 0) {
            largest = l;
        } else {
            largest = index;
        }
        if (r < list.size() && list.get(r).compareTo(list.get(largest).value) > 0) {
            largest = r;
        }
        if (largest != index) {
            Collections.swap(list, index, largest);
            swaps += 2;
            heapify(largest);
        }
    }

    private int parent(int index) {
        return (index - 1) / 2;
    }

    private int left(int index) {
        return 2 * index + 1;
    }

    private int right(int index) {
        return 2 * index + 2;
    }

    private void traversePreOrder(StringBuilder sb, String padding, String pointer, int index) {
        if (index < list.size()) {
            sb.append(padding);
            sb.append(pointer);
            sb.append(list.get(index).value);
            sb.append("\n");

            StringBuilder paddingBuilder = new StringBuilder(padding);
            paddingBuilder.append("│  ");

            String paddingForBoth = paddingBuilder.toString();
            String pointerForRight = "└──";
            String pointerForLeft = "├──"; //(node.right != null) ? "├──" : "└── "

            traversePreOrder(sb, paddingForBoth, pointerForLeft, left(index));
            traversePreOrder(sb, paddingForBoth, pointerForRight, right(index));
        }
    }

    public void print() {
        StringBuilder sb = new StringBuilder();
        traversePreOrder(sb, "", "", 0);
        System.out.print(sb.toString());
    }

    public static void demo(int size) {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        Collections.shuffle(list);
        ListHeap<Integer> heap = new ListHeap<>();

        System.out.print("Random list of size " + size + " ");
        System.out.println(list);
        System.out.println("----------------------------------------------------");

        for (Integer temp : list) {
            heap.insert(temp);
            System.out.println("Inserting: " + temp + "\n");
            heap.print();
        }
        System.out.println("Inserting finished");
        System.out.println("----------------------------------------------------");

        for (int i = 0; i < size; i++) {
            System.out.println("Extracting max: " + heap.extractMax() + "\n");
            heap.print();
        }

    }
}