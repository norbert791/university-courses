package mps.lista7.zad2;

import java.util.Arrays;

public final class Simulation {
    private final RandomNumberGenerator generator = new XoroshiroAdapter();
    /**
     * The first collision (iteration at which an urn with more than one ball occurred at first)
     */
    private int Bn = -1;
    /**
     * Number of empty urns after n throws
     */
    private int Un = -1;
    /**
     * Max of number of balls in one urn
     */
    private int Ln = -1;
    /**
     * The first iteration at which each urn had at least one ball
     */
    private int Cn = -1;
    /**
     * The first iteration at which each urn had at least two balls
     */
    private int Dn = -1;
    /**
     *  Dn - Cn as the name implies (How many iterations were needed' after Cn happened before Dn happened ?)
     */
    private int DnSubCn = -1;

    /**
     * Simulates putting balls in random urn until each one of them had at least two balls inside
     * @param n Number of urns
     * @param d Number of choices
     */
    public void runSimulation(int n, int d) {
        int[] array = new int[n];
        int randomUrn;
        int counter = 0;
        int numOfOnes = 0;
        int numOfTwos = 0;

        boolean bnSwitch = true;
        boolean CnSwitch = true;

        // generating random numbers until each urn has at least two balls
        while (numOfTwos < n) {
            counter++; //We want to index our 'throws' with positive numbers
            randomUrn = pickUrn(array, n, d);
            array[randomUrn]++; //Updating number of balls in an urn
            if (array[randomUrn] == 1) { // How many urns have at least one ball? (computing Cn)
                numOfOnes++;
            }
            else if (array[randomUrn] == 2) { // How many urns have at least two balls? (computing Dn)
                numOfTwos++;
                if (bnSwitch) {
                    bnSwitch = false;
                    Bn = counter;
                }
            }
            if(CnSwitch && numOfOnes == n){
                Cn = counter;
                CnSwitch = false;
            }
            // Computing Un and Ln after n-th throw
            if (counter == n) {
                Un = calcNumOfZeroes(array);
                Ln = Arrays.stream(array).max().getAsInt();
            }
        }
        // Computing Dn and DnSubCn
        Dn = counter;
        DnSubCn = Dn - Cn;
    }

    public SimulationRecord getRecord(){
        return new SimulationRecord(Bn, Un, Ln, Cn, Dn, DnSubCn);
    }

    private int calcNumOfZeroes(final int[] array) {
        int result = 0;
        for (int el : array
             ) {
            result++;
        }
        return result;
    }
    private int pickUrn(int[] UrnArray, int n, int d){
        int[] random = generator.generateRandomUintArray(d, n);
        int min = random[0];
        for (int el : random
              ) {
            if (UrnArray[el] < UrnArray[min]){
                min = el;
            }
        }
        return min;
    }
}
