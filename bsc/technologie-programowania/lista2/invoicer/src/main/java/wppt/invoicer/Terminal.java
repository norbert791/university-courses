package wppt.invoicer;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Shell for user's operations.
 */
public class Terminal {
    private final CustomerManager manager = new MyManager();
    private final UserInterface ui = new MyUI();
    private final DbManager db = new DbManager();
    public final Customer[] getCustomers() {
        return manager.getCustomers();
    }
    public final void addItem(Item item) {
        manager.addItem(item);
    }
    public final Invoice[] getInvoices() throws IndexOutOfBoundsException {
        return manager.getInvoices();
    }
    public final void createInvoice(Customer customer, String date) {
        manager.createInvoice(customer, date);
    }
    public final void run() {
        /*boolean works = true;
        Scanner input = new Scanner(System.in);
        int choice;
        while(works) {
            try{
                System.out.println("Select option:");
                System.out.println("Add Item(s) : 1");
                System.out.println("Select Customer : 2");
                System.out.println("Print Customers : 3");
                System.out.println("New Invoice : 4");
                System.out.println("add new Invoice to the selected customer : 5");
                System.out.println("Clear the list of items : 6");
                System.out.println("Print Invoices of [insert number] customer :7");
                System.out.println("Print all invoices : 8");
                System.out.println("Import from DB: 9");
                System.out.println("Export to DB : 10");
                System.out.println("Connect to DB : 11");
                System.out.println("Exit: 12");

                choice = Integer.parseInt(input.next());
                switch(choice){
                    case 1 -> ui.addItem(manager);
                    case 2 -> { int i = Integer.parseInt(input.next()); manager.selectCustomer(i); }
                    case 3 -> ui.printCustomers(manager);
                    case 4 -> ui.createInvoice(manager);
                    case 5 -> { String tempDate = input.next(); manager.createInvoice(tempDate); }
                    case 6 -> manager.flush();
                    case 7 -> { int i = Integer.parseInt(input.next()); ui.printInvoices(manager); }
                    case 8 -> ui.printInvoices(manager);
                    case 9 -> db.importDataBase();
                    case 10 -> db.exportDataBase();
                    case 11 -> db.connect("");
                    case 12 -> { return; }
                    default -> { System.out.println("incorrect option"); }
                }
            }
            catch (IOException e){
                System.out.println(e.getMessage());
            }
            catch (IndexOutOfBoundsException e) {
                System.out.println("Incorrect customer");
            }
            catch (InputMismatchException e) {
                System.out.println("Incorrect argument");
            }
            catch (NumberFormatException e) {
                System.out.println("Incorrect argument format");
            }
        }*/
    }
    public static void main(String[] args) {
        Terminal terminal = new Terminal();
        terminal.run();
    }
}
