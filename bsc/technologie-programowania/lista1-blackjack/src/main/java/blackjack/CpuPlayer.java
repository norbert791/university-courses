package blackjack;

public class CpuPlayer extends Player {
    /**
     * decides whether it should continue the game
     * @param numberOfPlayerCards number of opponent's cards
     * @return true if decides to make a call and finish the game
     */
    public boolean analyze(int numberOfPlayerCards){
        if(numberOfPlayerCards > 3 || evaluate() > 16){return false;}
        else{ return true;}
    }

}
