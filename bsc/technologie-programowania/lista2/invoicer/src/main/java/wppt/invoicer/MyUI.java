package wppt.invoicer;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;

import java.io.IOException;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * UI implementation.
 */
public final class MyUI implements UserInterface {
    /**
     * utilized data base manager.
     */
    private DataBaseManager defaultDatabase;
    /**
     * Displayed window.
     */
    private BasicWindow window;
    /**
     * Manages all windows within terminal.
     */
    private MultiWindowTextGUI gui;
    /**
     * Utilized customer manager.
     */
    private CustomerManager defaultCustomerManager;
    MyUI() {
        try {
            final Terminal terminal = new DefaultTerminalFactory().createTerminal();
            final Screen screen = new TerminalScreen(terminal);
            screen.startScreen();
            window = new BasicWindow();
            gui = new MultiWindowTextGUI(screen, new DefaultWindowManager(),
                    new EmptySpace(TextColor.ANSI.BLUE));
        }
        catch (IOException e) {
            System.out.println("Failed to initialized the window");
        }
    }
    /**
     *  Date insertion
     */
    private class DatePrompt extends Panel {
         DatePrompt(final CustomerManager customerManager) {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            this.addComponent(new Label("Podaj date"));
            final TextBox textBox = new TextBox();
            this.addComponent(textBox);
            this.addComponent(new Button("Dodaj", new Runnable() {
                @Override
                public void run() {
                       try {
                           customerManager.createInvoice(textBox.getText());
                           final Panel panel = new Panel();
                           panel.addComponent(
                                   new Label("Dodano fakture"));
                           gui.removeWindow(window);
                           printWindow(panel);
                       }
                       catch (NullPointerException e) {
                           final Panel panel = new Panel();
                           panel.addComponent(
                                   new Label("Nie wybrano klienta"));
                           printWindow(panel);
                       }
                }
            }));
        }
    }
    /**
     * Representation of invoice.
     */
    private class InvoicePanel extends Panel {
        InvoicePanel(final Invoice invoice) {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            final Table<String> table = new Table<>("L.porz.", "Id", "Nazwa",
                    "Cena za jednostke", "Ilosc", "Rodzaj Ilosci",
                    "Podatek", "Cena calkowita Netto");
            final Item[] temp = invoice.getItems();
            for (int i = 0; i < temp.length; i++) {
                table.getTableModel().addRow(String.valueOf(i + 1),
                    String.valueOf(temp[i].getId()),
                    temp[i].getName(),
                    String.valueOf(temp[i].getUnitPrice()),
                    String.valueOf(temp[i].getQuantity()),
                    temp[i].getQuantitySpecifier(),
                    temp[i].getTax(), String.valueOf(temp[i].getTotalPrice()));
            }
            final Table<String> customer = new Table<>(
                    "NIP", "Imie", "Nazwisko", "Adres", "Data");
            customer.getTableModel().addRow(invoice.getNip(),
                    invoice.getName(), invoice.getLastName(),
                    invoice.getAddress(), invoice.getDate());
            this.addComponent(customer);
            this.addComponent(table);
        }
    }
    /**
     * Item data insertion.
     */
    private class ItemPrompt extends Panel {

        /**
         * Used for inserting id.
         * The magic var is for enforcing int input
         */
        private final TextBox id =
                new TextBox().setValidationPattern(Pattern.compile("[0-9]*"));
        /**
         * Used for inserting name.
         */
        private final TextBox name = new TextBox();
        /**
         * Used for inserting unitPrice.
         * The magic var is for enforcing float format
         */
        private final TextBox unitPrice =
                new TextBox().setValidationPattern(
                        Pattern.compile("^([+-]?\\d*\\.?\\d*)$"));
        /**
         * Used for inserting quantity.
         * The magic var is for enforcing float input
         */
        private final TextBox quantity =
                new TextBox().setValidationPattern(
                        Pattern.compile("^([+-]?\\d*\\.?\\d*)$"));
        /**
         * Used for inserting quantity.
         */
        private final TextBox quantitySpecifier = new TextBox();

        ItemPrompt(final CustomerManager customerManager) {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            final Panel tags = new Panel();
            tags.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            tags.addComponent(new Label("id\t"));
            tags.addComponent(new Label("Nazwa\t"));
            tags.addComponent(new Label("Cena za jednostke\t"));
            tags.addComponent(new Label("Ilosc\t"));
            tags.addComponent(new Label("Rodzaj jednostki\t"));
            final Panel fields = new Panel();
            fields.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            fields.addComponent(id);
            fields.addComponent(name);
            fields.addComponent(unitPrice);
            fields.addComponent(quantity);
            fields.addComponent(quantitySpecifier);
            this.addComponent(tags);
            this.addComponent(fields);
            new Button("Dodaj!", new Runnable() {
                @Override
                public void run() {
                    final Item item = new Item(Integer.parseInt(id.getText()),
                            name.getText(),
                            Float.parseFloat(unitPrice.getText()),
                            Float.parseFloat(quantity.getText()),
                            quantitySpecifier.getText());
                    customerManager.addItem(item);
                    id.setText("");
                    name.setText("");
                    unitPrice.setText("");
                    quantity.setText("");
                    quantitySpecifier.setText("");
                }
            }).addTo(this);
        }

    }

    /**
     * Customer data insertion.
     */
    private class CustomerPrompt extends Panel {
        CustomerPrompt(final CustomerManager customerManager) {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            final Panel tags = new Panel();
            tags.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            tags.addComponent(new Label("NIP\t"));
            tags.addComponent(new Label("Imie\t"));
            tags.addComponent(new Label("Nazwiskot"));
            tags.addComponent(new Label("Adres\t"));
            tags.addComponent(new Label("Data"));
            final Panel fields = new Panel();
            fields.setLayoutManager(new LinearLayout(Direction.HORIZONTAL));
            fields.addComponent(nip);
            fields.addComponent(name);
            fields.addComponent(lastName);
            fields.addComponent(address);
            fields.addComponent(date);
            this.addComponent(tags);
            this.addComponent(fields);
            new Button("Dodaj!", new Runnable() {
                @Override
                public void run() {
                    final Customer customer = new Customer(
                            nip.getText(), name.getText(),
                            lastName.getText(), address.getText());
                    customerManager.createInvoice(customer, date.getText());
                    CustomerPrompt.this.removeAllComponents();
                    CustomerPrompt.this.addComponent(
                            new Label("Dodano fakture"));
                }
            }).addTo(this);
        }

        /**
         * Used for nip input.
         * the magic var is for enforcing int input only
         */
        private final TextBox nip = new TextBox().
                setValidationPattern(Pattern.compile("[0-9]*"));
        /**
         * Used for name input.
         */
        private final TextBox name = new TextBox();
        /**
         * Used for last name input.
         */
        private final TextBox lastName = new TextBox();
        /**
         * Used for address input.
         */
        private final TextBox address = new TextBox();
        /**
         * Used for date input.
         */
        private final TextBox date = new TextBox();
    }

    /**
     * Main menu.
     */
    private class MainMenu extends Panel {
        MainMenu() {
            this.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            this.addComponent(new Button("Dodaj przedmiot", new Runnable() {
                @Override
                public void run() {
                    addItem(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button("Pokaz klientow", new Runnable() {
                @Override
                public void run() {
                    printCustomers(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button("Pokaz faktury", new Runnable() {
                @Override
                public void run() {
                    printInvoices(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button(
                    "Pokaz faktury wybranego klienta", new Runnable() {
                @Override
                public void run() {
                    printSelectedInvoices(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button(
                    "Dodaj fakture do wybranego klienta", new Runnable() {
                @Override
                public void run() {
                    addInvoice(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button(
                    "Stworz nowa fakture", new Runnable() {
                @Override
                public void run() {
                    createInvoice(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button("Wyczysc liste przedmiotow", new Runnable() {
                @Override
                public void run() {
                    defaultCustomerManager.flush();
                }
            }));
            this.addComponent(new Button("Wczytaj baze danych", new Runnable() {
                @Override
                public void run() {
                    defaultDatabase.importDataBase(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button("Zapisz baze danych", new Runnable() {
                @Override
                public void run() {
                    defaultDatabase.exportDataBase(defaultCustomerManager);
                }
            }));
            this.addComponent(new Button("Polacz z baza danych", new Runnable() {
                @Override
                public void run() {
                    defaultDatabase.connect("");
                }
            }));
            this.addComponent(new Button("Wyjdz", new Runnable() {
                @Override
                public void run() {
                    System.exit(0);
                }
            }));
        }
    }
    @Override
    public void printInvoices(final CustomerManager customerManager) {
        final Panel panel = new Panel();
        panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        for (final Invoice invoice : customerManager.getInvoices()) {
            panel.addComponent(new InvoicePanel(invoice));
        }
        printWindow(panel);
    }
    @Override
    public void printCustomers(final CustomerManager customerManager) {
        final Customer[] customers = customerManager.getCustomers();
        String selectedCustomerNip;
        try {
            selectedCustomerNip =
                    customerManager.selectedCustomerInvoices()[0].getNip();
        }
        catch (NullPointerException e) {
            selectedCustomerNip = null;
        }
        final String selected = "+++";
        final String notSelected = "---";
        final Panel panel = new Panel();
        final Table<String> customer = new Table<>("L. porz.",
                "NIP", "Imie", "Nazwisko", "Adres", "Selected");
        for (int i = 0; i < customers.length; i++) {
            customer.getTableModel().addRow(String.valueOf(i),
                    customers[i].getNip(), customers[i].getName(),
                    customers[i].getLastName(), customers[i].getAddress(),
                    Objects.equals(customers[i].getNip(),
                            selectedCustomerNip) ? selected : notSelected);
        }
        customer.setSelectAction(new Runnable() {
            /**
             * length of customer table
             */
            private final int horizontalLength =
                    customer.getTableModel().getColumnCount();
            /**
             * height of customer table
             */
            private final int verticalLength =
                    customer.getTableModel().getRowCount();
            @Override
            public void run() {
                for (int i = 0; i < verticalLength; i++) {
                    customer.getTableModel().setCell(
                            horizontalLength - 1, i, notSelected);
                }
                customer.getTableModel().setCell(
                        horizontalLength - 1,
                        customer.getSelectedRow(), selected);
                customerManager.selectCustomer(
                        Integer.parseInt(customer.getTableModel().
                        getCell(0, customer.getSelectedRow())));
            }
        });
        panel.setLayoutManager(new GridLayout(1));
        panel.addComponent(customer);
        printWindow(panel);

    }
    @Override
    public void addItem(final CustomerManager customerManager) {
        final ItemPrompt panel = new ItemPrompt(customerManager);
        printWindow(panel);

    }
    @Override
    public void createInvoice(final CustomerManager customerManager) {
        final CustomerPrompt customerPrompt = new CustomerPrompt(customerManager);
        printWindow(customerPrompt);
    }
    @Override
    public void addInvoice(final CustomerManager customerManager) {
        final DatePrompt datePrompt = new DatePrompt(customerManager);
        printWindow(datePrompt);
    }
    @Override
    public void printSelectedInvoices(final CustomerManager customerManager) {
        final Panel panel = new Panel();
        try {
            panel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
            for (final Invoice invoice
                    : customerManager.selectedCustomerInvoices()) {
                panel.addComponent(new InvoicePanel(invoice));
            }
        }
        catch (NullPointerException e) {
            panel.addComponent(new Label("Nie wybrano zadnego klienta"));
        }
        printWindow(panel);
    }

    private void showMenu() {
        gui.removeWindow(window);
        window = new BasicWindow();
        window.setComponent(new MainMenu());
        gui.addWindowAndWait(window);
    }
    private void printWindow(final Panel panel) {
        window = new BasicWindow();
        window.setCloseWindowWithEscape(true);
        window.setComponent(panel);
        gui.addWindow(window);
    }
    @Override
    public void initialize(final CustomerManager customerManager,
                           final DataBaseManager dataBaseManager) {
        this.defaultCustomerManager = customerManager;
        this.defaultDatabase = dataBaseManager;
        showMenu();
    }
}
