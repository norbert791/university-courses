package blackjack;
import java.util.ArrayList;
import java.util.Comparator;

public class Player {
    private final ArrayList<Card> hand = new ArrayList<>();
    public final void draw (){
        hand.add(Card.createRandom());
        hand.sort(Comparator.comparingInt(Card::getValue));
    }
    public Player(){ draw(); draw(); }
    public final String showHand(){
        StringBuilder result = new StringBuilder();
        for (Card card:hand) {
            result.append(card).append(' ');
        }
            return result.toString();
    }
    public final int numberOfCards(){return hand.size();}
    public final int evaluate(){
        int result = 0;
        for(int i = 0; i < hand.size() - 1; i++){
            result += hand.get(i).getValue();
        }
        int temp = hand.get(hand.size() - 1).getValue();
        if(temp < 11){
           result += temp;
        }
        else{
            result += aceValue(result);
        }
        return result;
    }
    private int aceValue(int k){
        if(Math.abs(k + 1 - 21) < Math.abs(k + 11 - 21) || k + 11 > 21){
            return 1;
        }
        else{
            return 11;
        }
    }
}
