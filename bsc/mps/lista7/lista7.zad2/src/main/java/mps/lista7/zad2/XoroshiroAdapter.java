package mps.lista7.zad2;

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
}

