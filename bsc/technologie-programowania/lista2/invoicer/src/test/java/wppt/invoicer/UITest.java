package wppt.invoicer;
import org.junit.Test;

import static org.junit.Assert.*;
import java.io.IOException;

public class UITest {
    /*@Test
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
    @Test
    public void customersDisplayTest() {
        CustomerManager testManager = new MyManager();
        Item testItem1 = new Item(1, "mleko", 3.29f, 2.0f, "litr");
        Item testItem2 = new Item(2, "maslo", 3.29f, 1.0f, "kg");
        Customer testCustomer1 = new Customer("1488", "John", "Doe", "8 Maja 3/1;");
        Customer testCustomer2 = new Customer("21", "John", "Doe", "Legnicka 21/3");
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer1, "21-02-21r.");
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer2,"21-02-21r.");
        MyUI ui = new MyUI();
        boolean works = true;
        try {
            ui.printCustomers(testManager.getCustomers());
        }
        catch (IOException e){
            works = false;
        }
        assertTrue(works);
    }
    @Test
    public void ItemAddingTest(){
        MainClass terminal = new MainClass();
        MyUI ui = new MyUI();
        boolean works = true;
        try {
            ui.addItem(terminal);
        }
        catch (IOException e){
            works = !works;
        }
        assertTrue(works);
    }
    @Test
    public void CreatingInvoiceTest(){
        MainClass terminal = new MainClass();
        terminal.addItem(new Item(1,"mleko", 2.41f, 2.0f, "liter"));
        MyUI ui = new MyUI();
        boolean works = true;
        try {
            ui.createInvoice(terminal);
        }
        catch (IOException e){
            works = !works;
        }
        assertTrue(works);
        assertEquals(terminal.getInvoices()[0].getItems()[0].getId(),1);
    }*/
}