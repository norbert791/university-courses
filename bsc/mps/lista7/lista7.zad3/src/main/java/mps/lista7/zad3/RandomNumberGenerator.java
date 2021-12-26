package mps.lista7.zad3;

public interface RandomNumberGenerator {
    /**
     * Return value between 0 (inclusive) and given parameter exclusive
     * @param range The upper bound of the range
     * @return randomly, equally distributed random int belonging to [0,range)
     */
    int generateUint(int range);
    int [] generateRandomUintArray(int length, int range);
    int [] generateRandomPermutation(int range);
}
