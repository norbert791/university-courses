package wppt.invoicer;

/**
 * Provides logic for customers and invoices.
 */
public interface CustomerManager {
    /**
     * Selects a customer by list index on the list.
     * @param index Customer's index on the customer list.
     * @throws IndexOutOfBoundsException equal or
     * larger to number of customers in the system.
     */
    void selectCustomer(int index) throws IndexOutOfBoundsException;

    /**
     * Ads item to the cart. The "cart" may be used to create
     * invoice for selected customer.
     * @param item - item to be added to the current order.
     */
    void addItem(Item item);

    /**
     * Gets invoices of target customer.
     * @return Array containing customer's invoices
     * @throws NullPointerException When no customer is not selected
     * is shorter tha
     */
    Invoice[] selectedCustomerInvoices() throws NullPointerException;

    /**
     * Get all invoices.
     * @return Array containing every customer's invoices
     */
    Invoice[] getInvoices();

    /**
     * Get all customers.
     * @return Array containing all customers' invoices.
     */
    Customer[] getCustomers();

    /**
     * Creates invoice assigned to the selected customer.
     * @param date The date of transaction.
     * @throws NullPointerException when no customer has been selected
     */
    void createInvoice(String date) throws NullPointerException;

    /**
     * Creates invoice using new customer.
     * If new customer already exists in,
     * the new invoice will be assigned to him.
     * Matched on nip String.
     * @param newCustomer customer to whom the invoice will be added.
     * @param date the date of transaction
     */
    void createInvoice(Customer newCustomer, String date);

    /**
     * Flushes current list of items.
     */
    void flush();
}
