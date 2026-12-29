package blackjack;
import java.util.Random;

public enum Card{
    TWO(2,"2"),THREE(3, "3"),FOUR(4,"4"),
    FIVE(5,"5"),SIX(6,"6"),SEVEN(7,"7"),EIGHT(8,"8"),
    NINE(9,"9"),TEN(10,"10"),JACK(10,"J"),QUEEN(10,"Q"),
    KING(10,"K"),
    //Ace's value is symbol, as per rules it has case-dependant.
    ACE(11,"A");
    private final int value;
    private final String symbol;
    private Card(int value, String symbol ){
        this.value = value;
        this.symbol = symbol;
    }
    private static final Random nextInt = new Random();
    public static Card createRandom(){
        int i = nextInt.nextInt(13) + 2;
        Card result;
        result = switch(i){
            case 2 -> Card.TWO;
            case 3 -> Card.THREE;
            case 4 -> Card.FOUR;
            case 5 -> Card.FIVE;
            case 6 -> Card.SIX;
            case 7 -> Card.SEVEN;
            case 8 -> Card.EIGHT;
            case 9 -> Card.NINE;
            case 10 -> Card.TEN;
            case 11 -> Card.JACK;
            case 12 -> Card.QUEEN;
            case 13 -> Card.KING;
            case 14 -> Card.ACE;
            //The default should never be reachable
            default -> null;
        };
        return result;
    }
    public int getValue(){return value;}
    public String getSymbol(){return symbol;}
}
