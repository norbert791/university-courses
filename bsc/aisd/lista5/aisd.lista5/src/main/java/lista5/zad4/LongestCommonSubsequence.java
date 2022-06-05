package lista5.zad4;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

public class LongestCommonSubsequence<T extends Comparable<T>> {

    long comparisons = 0;

    public void clear() {
        comparisons = 0;
    }

    public long getComparisons() {
        return comparisons;
    }

    public List<T> longestCommonSubsequence(List<T> list1, List<T> list2) {
        List<T> result = new ArrayList<>();
        int[][] matrix = new int[list1.size() + 1][list2.size() + 1];
        for (int i = 1; i <= list1.size(); i++) {
            for (int j = 1; j <= list2.size(); j++) {
                if (list1.get(i - 1).compareTo(list2.get(j - 1)) == 0) {
                    comparisons++;
                    matrix[i][j] = matrix[i - 1][j - 1] + 1;
                } else {
                    matrix[i][j] = Math.max(matrix[i - 1][j], matrix[i][j - 1]);
                }
            }
        }
        int i = list1.size();
        int j = list2.size();
        while (i > 0 && j > 0) {
            if (list1.get(i - 1).compareTo(list2.get(j - 1)) == 0) {
                comparisons++;
                result.add(list1.get(i - 1));
                i--;
                j--;
            } else if (matrix[i][j - 1] > matrix[i - 1][j]) {
                j--;
            } else {
                i--;
            }
        }
        Collections.reverse(result);
        return result;
    }

    public static void main(String[] args) {
        LongestCommonSubsequence<Integer> lcs = new LongestCommonSubsequence<>();

        final int listSize = 50;

        Function<Integer, List<Integer>> randomList = (size) -> {
            List<Integer> list = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                list.add(ThreadLocalRandom.current().nextInt(0, 2 * size + 1));
            }
            return list;
        };

        List<Integer> list1 = randomList.apply(listSize);

        List<Integer> list2 = randomList.apply(listSize);

        System.out.println("List 1: " + list1);
        System.out.println("List 2: " + list2);

        List<Integer> result = lcs.longestCommonSubsequence(list1, list2);

        System.out.println("result: " + result);
    }
}
