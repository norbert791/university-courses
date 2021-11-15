package wppt.invoicer;

public interface CustomerManager {
    /**
     * Selects a customer by list index on the list.
     * @param index Customer's index on the customer list.
     * @throws IndexOutOfBoundsException equal or larger to number of customers in the system.
     */
    public void selectCustomer(int index) throws IndexOutOfBoundsException;

    /**
     * Ads item to the cart. The "cart" may be used to create invoice for selected customer.
     * @param id Id of the item.
     * @param name product / service name
     * @param unitPrice Price for the unit of product / service
     * @param quantity Quantity of the product / service
     * @param quantitySpecifier The specifier for quantity, e.g. kg, m
     */
    public void addItem(int id, String name, float unitPrice, float quantity,
                        String quantitySpecifier);
    public String[][] getInvoices(int index) throws IndexOutOfBoundsException;
    public String[][] getInvoices();
    public String[][] getCustomers();

    /**
     * Creates invoice assigned to the selected customer
     * @param date The date of transaction.
     * @throws NullPointerException when no customer has been selected
     */
    public void createInvoice(String date) throws NullPointerException;

    /**
     * Creates invoice using new customer.
     * If new customer already exists in,
     * the new invoice will be assigned to him.
     * Matched on nip String.
     * @param nip customer's nip
     * @param name customer's name
     * @param lastName customer's last name
     * @param address customer's address
     * @param date the date of transaction
     */
    public void createInvoice(String nip, String name, String lastName, String address, String date);
}
