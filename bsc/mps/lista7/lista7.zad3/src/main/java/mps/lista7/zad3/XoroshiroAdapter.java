package mps.lista7.zad3;

import java.security.cert.X509Certificate;
import java.util.random.RandomGenerator;

public class XoroshiroAdapter implements RandomNumberGenerator{
    private final RandomGenerator xoroshiro = RandomGenerator.of("Xoroshiro128PlusPlus");
    public int generateUint(int range){
        return xoroshiro.nextInt(range);
    }
    public int [] generateRandomUintArray(int length, int range){
        return xoroshiro.ints(length, 0, range).toArray();
    }
    public int [] generateRandomPermutation(int range){
        int[] array = new int[range];
        int j = 0;
        int t;

        for(int i = 0; i < range; i++){
            array[i] = i + 1;
        }
        //Improved Fisher–Yates shuffle
        for(int i = 0; i < range - 1; i++){
            j = generateUint(i + 1);
            t = array[j];
            array[j] = array[i];
            array[i] = t;
        }
        return array;
    }
}

