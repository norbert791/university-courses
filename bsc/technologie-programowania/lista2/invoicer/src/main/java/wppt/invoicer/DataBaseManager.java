package wppt.invoicer;

/**
 * Privudes logic for dataBase operations.
 */
public interface DataBaseManager {
    /**
     * Imports dataBase to the @see CustomerManager.
     */
    void importDataBase();

    /**
     * Exports dataBase from @see CustomerManager.
     */
    void exportDataBase();

    /**
     * Connects to database given by url.
     * @param url address of database user wants to connect to
     */
    void connect(String url);
}
