package wppt.invoicer;
import org.junit.Test;

import static org.junit.Assert.*;
import java.io.IOException;

public class UITest {
    @Test
    public void invoiceDisplayTest() {
        CustomerManager testManager = new MyManager();
        Item testItem1 = new Item(1, "mleko", 3.29f, 2.0f, "litr");
        Item testItem2 = new Item(2, "maslo", 3.29f, 1.0f, "kg");
        Customer testCustomer1 = new Customer("1488", "John", "Doe", "8 Maja 3/1;");
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer1, "21-02-21r.");
        MyUI ui = new MyUI();
        boolean works = true;
        try {
            ui.printInvoices(testManager.getInvoices());
        }
        catch (IOException e){
            works = false;
        }
        assertTrue(works);
    }
}