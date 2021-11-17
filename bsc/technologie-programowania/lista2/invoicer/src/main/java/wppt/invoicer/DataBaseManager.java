package wppt.invoicer;

/**
 * Privudes logic for dataBase operations.
 */
public interface DataBaseManager {
    /**
     * Imports dataBase to the @see CustomerManager.
     * @param customerManager to whom it should insert database.
     */
    void importDataBase(CustomerManager customerManager);

    /**
     * Exports dataBase from @see CustomerManager.
     * @param customerManager from whom it should export data.
     */
    void exportDataBase(CustomerManager customerManager);

    /**
     * Connects to database given by url.
     * @param url address of database user wants to connect to
     */
    void connect(String url);
}
