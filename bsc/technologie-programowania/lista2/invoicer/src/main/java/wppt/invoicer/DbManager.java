package wppt.invoicer;

/**
 * Dummy class.
 */
public class DbManager implements DataBaseManager {
    @Override
    public void connect(final String url) {
        return;
    }

    @Override
    public void importDataBase(final CustomerManager customerManager) {
        return;
    }

    @Override
    public void exportDataBase(final CustomerManager customerManager) {
        return;
    }
}
