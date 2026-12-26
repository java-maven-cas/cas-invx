package ph.com.guanzongroup.cas.invx.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.invx.model.Model_Classification_Config;
import ph.com.guanzongroup.cas.invx.model.Model_Inv_Ledger;
import ph.com.guanzongroup.cas.invx.model.Model_Inv_Master;
import ph.com.guanzongroup.cas.invx.model.Model_Inv_Serial;
import ph.com.guanzongroup.cas.invx.model.Model_Inv_Serial_Ledger;
import ph.com.guanzongroup.cas.invx.model.Model_Inv_Serial_Registration;
import ph.com.guanzongroup.cas.invx.model.Model_Inventory;
import ph.com.guanzongroup.cas.invx.model.Model_InventorySuperseded;
import ph.com.guanzongroup.cas.invx.model.Model_Inventory_Child_Unit;
import ph.com.guanzongroup.cas.invx.model.Model_Inventory_Supplier;

/**
 * Creates the inventory models (same method names, metadata and tables as
 * cas-inv's InvModels). Each call gives a new model: cas-inv kept one per
 * factory (and InventorySuperseded() checked the wrong field, so it could
 * return null).
 */
public class InvModels {

    private final GRiderCAS poGRider;

    public InvModels(GRiderCAS applicationDriver) {
        poGRider = applicationDriver;
    }

    public Model_Inventory Inventory() {
        return init(new Model_Inventory(), "Model_Inventory", "Inventory");
    }

    public Model_InventorySuperseded InventorySuperseded() {
        return init(new Model_InventorySuperseded(), "Model_Inventory", "Inventory");
    }

    public Model_Inv_Master InventoryMaster() {
        return init(new Model_Inv_Master(), "Model_Inv_Master", "Inv_Master");
    }

    public Model_Inv_Serial InventorySerial() {
        return init(new Model_Inv_Serial(), "Model_Inv_Serial", "Inv_Serial");
    }

    public Model_Inv_Serial_Ledger InventorySerialLedger() {
        return init(new Model_Inv_Serial_Ledger(), "Model_Inv_Serial_Ledger", "Inv_Serial_Ledger");
    }

    public Model_Inv_Serial_Registration InventorySerialRegistration() {
        return init(new Model_Inv_Serial_Registration(), "Model_Inv_Serial_Registration", "Inv_Serial_Registration");
    }

    public Model_Classification_Config ClassificationConfig() {
        return init(new Model_Classification_Config(), "Model_xxxClassificationConfig", "xxxClassificationConfig");
    }

    public Model_Inventory_Supplier InventorySupplier() {
        return init(new Model_Inventory_Supplier(), "Model_Inv_Supplier", "Inv_Supplier");
    }

    public Model_Inv_Ledger InventoryLedger() {
        return init(new Model_Inv_Ledger(), "Model_Inv_Ledger", "Inv_Ledger");
    }

    public Model_Inventory_Child_Unit Inventory_Child_Unit() {
        return init(new Model_Inventory_Child_Unit(), "Model_Inventory_Child_Unit", "Inventory_Child_Unit");
    }

    private <T extends Model> T init(T foModel, String fsXML, String fsTable) {
        if (poGRider == null) {
            System.err.println("InvModels." + fsTable + ": Application driver is not set.");
            return null;
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXML);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
