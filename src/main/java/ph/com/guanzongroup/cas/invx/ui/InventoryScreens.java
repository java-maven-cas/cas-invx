package ph.com.guanzongroup.cas.invx.ui;

import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAction;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;

/**
 * The inventory screens cas-app opens, by the integsys menu objects
 * (xxxSysMenuOthers.sObjectNm) of the screens they replace: Inventory
 * Maintenance (with its ledger, serial and supplier windows) and the inventory
 * parameter (item) file. integsys' Inventory Child Unit screen was all
 * commented out, so it is not here.
 */
public class InventoryScreens implements ScreenProvider {

    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final String FXML = "/ph/com/guanzongroup/cas/invx/ui/";

    //the buttons user access can allow or deny; each screen hides the denied ones with
    //ScreenAccess in initialize(). Keep the keys the same in both places.
    static final ScreenAction NEW = ScreenAction.of("NEW", "New");
    static final ScreenAction UPDATE = ScreenAction.of("UPDATE", "Update");

    @Override
    public String getModule() {
        return "cas-invx";
    }

    @Override
    public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(ScreenEntry.of(InventoryMaintenanceController.class,
                FXML + "InventoryMaintenance.fxml", INTEGSYS + "InventoryMaintenanceController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(InventoryParamController.class,
                FXML + "InventoryParam.fxml", INTEGSYS + "InventoryParamController")
                .withActions(NEW, UPDATE));
        return laScreens;
    }
}
