package wppt.invoicer;

import java.io.IOException;

/**
 * UI interface.
 */
public interface UserInterface {
    void printInvoices(CustomerManager cm);
    void printCustomers(CustomerManager cm);
    void addItem (CustomerManager cm);
    void createInvoice (CustomerManager cm);
    void addInvoice (CustomerManager cm);
    void printSelectedInvoices(CustomerManager cm);
    UserInterface initialize(CustomerManager cm);
}
