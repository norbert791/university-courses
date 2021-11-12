package wppt.invoicer;

import java.util.Collection;

public interface Client {
    public Invoice [] getInvoices();
    public String [] getData();
    public void addInvoice(String [] data);
}
