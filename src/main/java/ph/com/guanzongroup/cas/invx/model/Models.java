package ph.com.guanzongroup.cas.invx.model;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;

/** Shared by the cas-invx models. */
final class Models {

    private Models() {
    }

    /**
     * A model could not read its metadata: log the real error (also when the
     * log wrapper is not set) and stop, as the cas-inv models did.
     */
    static void initFailed(LogWrapper foLog, Class<?> foModel, SQLException foError) {
        String lsMessage = foModel.getSimpleName() + ".initialize: " + foError.getMessage();
        if (foLog != null) {
            foLog.severe(lsMessage);
        } else {
            System.err.println(lsMessage);
        }
        System.exit(1);
    }
}
