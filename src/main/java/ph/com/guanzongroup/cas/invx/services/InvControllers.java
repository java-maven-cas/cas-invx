package ph.com.guanzongroup.cas.invx.services;

import java.sql.SQLException;
import ph.com.guanzongroup.appdriver.agent.services.Parameter;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.invx.InvMaster;
import ph.com.guanzongroup.cas.invx.InvSerial;
import ph.com.guanzongroup.cas.invx.Inventory;
import ph.com.guanzongroup.cas.invx.InventoryChildUnit;

/**
 * Creates the inventory controllers, set up as cas-inv's InvControllers did
 * (application driver, no parent, log wrapper, initialize; Inventory,
 * InventoryMaster and InventorySerial still start a new record). Each call
 * gives a new controller (cas-inv kept one per factory).
 */
public class InvControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public InvControllers(GRiderCAS applicationDriver, LogWrapper logWrapper) {
        poGRider = applicationDriver;
        poLogWrapper = logWrapper;
    }

    public Inventory Inventory() throws SQLException, GuanzonException {
        Inventory loController = init(new Inventory(), "Inventory");
        if (loController != null) {
            loController.newRecord();
        }
        return loController;
    }

    public InvMaster InventoryMaster() throws SQLException, GuanzonException {
        InvMaster loController = init(new InvMaster(), "InventoryMaster");
        if (loController != null) {
            loController.newRecord();
        }
        return loController;
    }

    public InvSerial InventorySerial() throws SQLException, GuanzonException {
        InvSerial loController = init(new InvSerial(), "InventorySerial");
        if (loController != null) {
            loController.newRecord();
        }
        return loController;
    }

    public InventoryChildUnit InventoryChildUnit() throws SQLException, GuanzonException {
        return init(new InventoryChildUnit(), "InventoryChildUnit");
    }

    private <T extends Parameter> T init(T foController, String fsName) throws SQLException, GuanzonException {
        if (poGRider == null) {
            if (poLogWrapper != null) {
                poLogWrapper.severe("InvControllers." + fsName + ": Application driver is not set.");
            }
            return null;
        }
        foController.setApplicationDriver(poGRider);
        foController.setWithParentClass(false);
        foController.setLogWrapper(poLogWrapper);
        foController.initialize();
        return foController;
    }
}
