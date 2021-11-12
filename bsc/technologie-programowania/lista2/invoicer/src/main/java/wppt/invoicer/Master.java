package wppt.invoicer;
import java.util.Collections;
import java.util.ArrayList;

public class Master {
    private ArrayList<Client> clients;
    private DataBaseManager database;
    private PDFGenerator generator;
    private Client clientSample = new ClientImplemantation();

    public void addClient(Client client){clients.add(client);}
    public void removeClient(Client client){clients.remove(client);}
    public Client[] getClients(){return clients.toArray(new Client[0]);};
    /**
     * Get list of all invoices that are assigned to clients.
     * @return Array of Invoices belonging to @see clients.
     */
    public Invoice [] getInvoices(){
        ArrayList<Invoice> result = new ArrayList<Invoice>();
        for (Client cl : clients){
            Collections.addAll(result, cl.getInvoices());
        }
        return result.toArray(new Invoice[0]);
    }

    /**
     * Get client's all invoices
     * @param client Client whose invoices are to be returned
     * @return Array of client's invoices
     */
    public Invoice [] getInvoices(Client client) {
        return client.getInvoices();
    }

    public Invoice [] getInvoices(String data){return new Invoice [0];} //TODO
}
