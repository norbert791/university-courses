package wppt.invoicer;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MyManagerTest {
    @Test
    public void CreatingInvoiceTest() {
        CustomerManager testManager = new MyManager();
        Item testItem1 = new Item(1,"mleko", 3.29f, 2.0f, "litr");
        Item testItem2 = new Item (2, "maslo", 3.29f, 1.0f, "kg");
        Customer testCustomer1 = new Customer("1488", "John", "Doe", "8 Maja 3/1;");
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer1,"21-02-21r.");
        Invoice[] testInvoices= testManager.getInvoices(0);
        assertEquals(testInvoices[0].getNip(), testCustomer1.getNip());
        assertEquals(testInvoices[0].getItems()[0].getTax(),"vat 23%");
        assertEquals(testInvoices[1].getName(), testCustomer1.getName());
    }
    @Test
    public void GettingCustomersTest() {
        CustomerManager testManager = new MyManager();
        Item testItem1 = new Item(1,"mleko", 3.29f, 2.0f, "litr");
        Customer testCustomer1 = new Customer("1488", "John", "Doe", "8 Maja 3/1;");
        testManager.addItem(testItem1);
        testManager.createInvoice(testCustomer1, "23");
        assertEquals(testManager.getCustomers()[0].getNip(), "1488" );
        boolean b = false;
        try{
            testManager.selectCustomer(2);
        }
        catch (ArrayIndexOutOfBoundsException e){
            b = true;
        }
        assertTrue(b);
    }
}
