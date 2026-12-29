package blackjack;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit test for simple App.
 */
public class AppTest 
{
    @Test
    public void shouldStayWithinScope(){
        for(int i = 0;i < 30;i++){
            assertNotNull(Card.createRandom());
        }
    }
}
