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
     * @param item - item to be added to the current order.
     */
    public void addItem(Item item);
    public Invoice[] getInvoices(int index) throws IndexOutOfBoundsException;
    public Invoice[] getInvoices();
    public Customer[] getCustomers();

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
     * @param newCustomer customer to whom the invoice will be added.
     * @param date the date of transaction
     */
    public void createInvoice(Customer newCustomer, String date);
    public void flush();
}
