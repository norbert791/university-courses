package wppt.invoicer;

/**
 * UI interface.
 */
public interface UserInterface {
    /**
     * Displays invoices.
     * @param customerManager customerManager
     * whose invoices are to be displayed
     */
    void printInvoices(CustomerManager customerManager);

    /**
     * Customers that should be displayed.
     * @param customerManager
     * whose customers are to be displayed
     */
    void printCustomers(CustomerManager customerManager);

    /**
     * Initializes interaction: Add item.
     * @param customerManager that is to receive the item
     */
    void addItem(CustomerManager customerManager);

    /**
     * Initializes interacion: Add Invoice.
     * @param customerManager that is to receive the Invoice
     */
    void createInvoice(CustomerManager customerManager);

    /**
     * Initializes interaction: Add Invoice to
     * the selected customer.
     * @param customerManager that is to receive the invoice
     */
    void addInvoice(CustomerManager customerManager);
    /**
     * Displays selected invoices.
     * @param customerManager whose selected customer's invoices
     *                        are to be displayed
     */
    void printSelectedInvoices(CustomerManager customerManager);

    /**
     * Initializes GUI with default database and customer manager.
     * @param customerManager default customerManager used by gui
     * @param dataBaseManager default dataBaseManager used by gui
     */
    void initialize(CustomerManager customerManager, DataBaseManager dataBaseManager);
}
