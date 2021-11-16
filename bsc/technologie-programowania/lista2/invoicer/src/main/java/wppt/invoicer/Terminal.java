package wppt.invoicer;

import java.io.IOException;
import java.util.InputMismatchException;
import java.util.Scanner;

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
    public final Invoice[] getInvoices(int index) throws IndexOutOfBoundsException {
        return manager.getInvoices(index);
    }
    public final void createInvoice(Customer customer, String date) {
        manager.createInvoice(customer, date);
    }
    public final void run() {
        boolean works = true;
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
                    case 1 -> ui.addItem(this);
                    case 2 -> { int i = Integer.parseInt(input.next()); manager.selectCustomer(i); }
                    case 3 -> ui.printCustomers(manager.getCustomers());
                    case 4 -> ui.createInvoice(this);
                    case 5 -> { String tempDate = input.next(); manager.createInvoice(tempDate); }
                    case 6 -> manager.flush();
                    case 7 -> { int i = Integer.parseInt(input.next()); ui.printInvoices(getInvoices(i)); }
                    case 8 -> ui.printInvoices(getInvoices());
                    case 9 -> db.importDataBase();
                    case 10 -> db.exportDataBase();
                    case 11 -> db.connect("");
                    case 12 -> { System.exit(0); }
                    default -> { System.out.println("Nie  poprawna opcja"); }
                }
            }
            catch (IOException e){
                System.out.println(e.getMessage());
            }
            catch (IndexOutOfBoundsException e) {
                System.out.println("Incorrect customer");
            }
            catch (InputMismatchException e) {
                System.out.println("Nie poprawny argument funkcji");
            }
            catch (NumberFormatException e) {
                System.out.println("Niepoprawny format argumentu");
            }
        }
    }
    public static void main(String[] args) {
        Terminal terminal = new Terminal();
        terminal.run();
    }
}
