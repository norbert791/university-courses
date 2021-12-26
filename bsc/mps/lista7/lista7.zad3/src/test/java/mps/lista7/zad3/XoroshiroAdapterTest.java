package mps.lista7.zad3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;

public class XoroshiroAdapterTest
{
    @Test
    public void generatesUnsignedIntCorrectly(){
        final int testedRange = 123;
        final int numOfTrials = 5 * testedRange;
        int generatedUnsignedInt;
        XoroshiroAdapter tested = new XoroshiroAdapter();
        for (int i = 0; i < testedRange; i++) {
            generatedUnsignedInt = tested.generateUint(testedRange);
            assertTrue(generatedUnsignedInt < testedRange && generatedUnsignedInt >= 0);
        }
    }
    @Test
    public void generateArrayCorrectly(){
        final int testedRange = 300;
        final int numOfTrials = 20;
        final int arrayLength = 50;
        int [] generatedUnsignedIntArray;
        XoroshiroAdapter tested = new XoroshiroAdapter();
        for (int i = 0; i < numOfTrials; i++){
            generatedUnsignedIntArray = tested.generateRandomUintArray(arrayLength, testedRange);
            assertTrue("Array length not equal to given parameter", generatedUnsignedIntArray.length == arrayLength);
            for (int element : generatedUnsignedIntArray
                 ) {
                assertTrue(element >= 0 && element < testedRange);
            }
        }
    }
    @Test
    public void generatePermutation(){
        boolean isUnique = true;
        int n = 100;
        XoroshiroAdapter tested = new XoroshiroAdapter();
        int[] array = tested.generateRandomPermutation(n);

        for(int i = 0; i < n - 1 && isUnique; i++){
            for(int j = i + 1; j < n; j++){
                if(array[i] == array[j]) {
                    isUnique = false;
                    break;
                }
            }
        }
        assertTrue(isUnique);
    }
}
