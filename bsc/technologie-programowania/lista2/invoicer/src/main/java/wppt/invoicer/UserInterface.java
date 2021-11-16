package wppt.invoicer;

import java.io.IOException;

public interface UserInterface {
    void printInvoices(Invoice[] invoices) throws IOException;
    void printCustomers(Customer[] customers) throws IOException;
    void addItem (wppt.invoicer.Terminal UIterminal) throws IOException;
    void createInvoice (wppt.invoicer.Terminal UIterminal) throws IOException;
}
