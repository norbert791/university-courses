package wppt.invoicer;

import java.io.IOException;

public interface UserInterface {
    public void printInvoices(Invoice[] invoices) throws IOException;
    public void printCustomers(Customer[] customers) throws IOException;
    public void addItem (wppt.invoicer.Terminal UIterminal) throws IOException;
    public void createInvoice (wppt.invoicer.Terminal UIterminal) throws IOException;
}
