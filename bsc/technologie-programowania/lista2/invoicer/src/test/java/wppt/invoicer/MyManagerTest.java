package wppt.invoicer;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Testts for MyManager
 */
public class MyManagerTest {
    /**
     * Test description:
     * Initialized CustomerManager (class: MyManager)
     * 1. Create two items
     * 2. Create two customers
     * 3. Add both items
     * 4. Create invoice with Customer1
     * 5. select customer 1
     * 6. add item both items
     * 7. create another invoice for selected customer
     * 8  add item 2
     * 9. create invoice for customer 2
     * The following assertions where created with MyManager specifically in mind.
     * The returned invoices are ordered with customer order first, and their order on customer's list 2nd.
     * ASSERTIONS:
     * Nip of the first invoice should be equal to the first customer's nip
     * the tax field of the first item in the first invoice should be equal to "vat 23%" @see SimpleTax
     * The 2nd invoice's name should be equal to customer1's name
     * Each invoice should contain two or fewer items (Is itemList flushed properly? @see InvoiceBuilder.flushItems()
     */
    @Test
    public void creatingInvoiceTest() {
        final CustomerManager testManager = new MyManager();
        final Item testItem1 = new Item(1,"mleko", 3.29f, 2.0f, "litr");
        final Item testItem2 = new Item (2, "maslo", 3.29f, 1.0f, "kg");
        final Customer testCustomer1 = new Customer("3333", "John", "Doe", "8 Maja 3/1;");
        final Customer testCustomer2 = new Customer("420", "Max", "Verstappen", "21st Street");
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer1,"21-02-21r.");
        testManager.selectCustomer(0);
        testManager.addItem(testItem1);
        testManager.addItem(testItem2);
        testManager.createInvoice("nov 2021");
        testManager.addItem(testItem2);
        testManager.createInvoice(testCustomer2, "nov 2021");
        testManager.selectCustomer(0);
        final Invoice[] testInvoices= testManager.selectedCustomerInvoices();
        assertEquals("Customer added incorrectly", testInvoices[0].getNip(), testCustomer1.getNip());
        assertEquals("TaxMaster not working", testInvoices[0].getItems()[0].getTax(),"vat 23%");
        assertEquals("Invoices creation not working", testInvoices[1].getName(), testCustomer1.getName());
        for (final Invoice invoice : testInvoices){
            assertTrue(invoice.getItems().length <= 2);
        }
    }

    /**
     * Test description:
     * Initialize testManager as interface
     * 1. Create and add item
     * 2. Create customer
     * 3. Create invoice using this customer
     * 4. Check if getCustomers() returns Customers array correctly by comparing their nips
     * 5. Check if IndexOutOfBoundary is thrown correctly
     */
    @Test
    public void gettingCustomersTest() {
        final CustomerManager testManager = new MyManager();
        final Item testItem1 = new Item(1,"mleko", 3.29f, 2.0f, "litr");
        final Customer testCustomer1 = new Customer("3333", "John", "Doe", "8 Maja 3/1;");
        testManager.addItem(testItem1);
        testManager.createInvoice(testCustomer1, "23");
        assertEquals("Customer getting failed", testManager.getCustomers()[0].getNip(), "3333" );
        boolean selected = false;
        try{
            testManager.selectCustomer(2);
        }
        catch (IndexOutOfBoundsException e){
            selected = true;
        }
        assertTrue("Selection failed", selected);
    }
}
