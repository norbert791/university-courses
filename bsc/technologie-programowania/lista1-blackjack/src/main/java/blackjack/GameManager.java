package blackjack;
import java.util.Scanner;

/**
 * This class manages our game.
 * This comment is added to test git push
 * I am really sorry
 */
public class GameManager {
    private static final Scanner input = new Scanner(System.in);
    public static void main(final String [] args) {
        String s;
        String p = "";
        GameManager singleGame = new GameManager();
        while (true) {
            System.out.println("Do you wish to start" + p + "? (y/n)");
            p = " again";
            s = input.nextLine();
            switch (s) {
                case "y":
                    break;
                case "n":
                    return;
                default:
                    continue;
            }
            singleGame.game();
        }
    }
    private void game(){
        Player player = new Player();
        CpuPlayer bot = new CpuPlayer();
        if (player.evaluate() == 21){System.out.println("You have blackjack! Your starting hand was " + player.showHand()); return; }
        if (bot.evaluate() == 21){System.out.println("The opponent has blackjack! Their hand is: " + bot.showHand()); return; }
        boolean playerActive = true;
        boolean botActive = true;
        String s = "";
            System.out.println("Your starting hand is: " + player.showHand());
            while (true){
                if (playerActive) {
                    System.out.println("Your decision? (draw/pass)");
                    s = input.nextLine();
                }
                switch (s) {
                    case "draw" -> {
                        player.draw();
                        System.out.println("Your hand is: " + player.showHand());
                    }
                    case "pass" -> playerActive = false;
                    default -> {continue; }
                }
                if (bot.analyze(player.numberOfCards())){
                    bot.draw();
                    System.out.println("Bot decides to draw");
                }
                else {
                    if (botActive){System.out.println("Bot passes"); }
                    botActive = false;
                }
                if (!botActive && !playerActive){
                    System.out.println("Showdown!");
                    System.out.println("You have " + player.showHand() + "with value: " + player.evaluate());
                    System.out.println("Bot has " + bot.showHand() + "with value: " + bot.evaluate());
                    if ((player.evaluate() > bot.evaluate() && player.evaluate() <= 21) || (bot.evaluate() > 21 && player.evaluate() < bot.evaluate())){
                        System.out.println("You win!");
                    }
                    else if (player.evaluate()  == bot.evaluate()){
                        System.out.println("Draw!");
                    }
                    else {
                        System.out.println("You lose!");
                    }
                    break;
                }
            }
    }
}
