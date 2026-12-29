package wppt.invoicer;

/**
 * Main class.
 */
public class MainClass {
    private final CustomerManager manager = new MyManager();
    private final UserInterface ui = new MyUI();
    private final DbManager db = new DbManager();
    public final void run() {
        ui.initialize(manager, db);
    }
    public static void main(final String[] args) {
        MainClass t = new MainClass();
        t.run();
    }
}
