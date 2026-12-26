package ph.com.guanzongroup.cas.invx.model;

import java.sql.SQLException;
import java.util.Date;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.ReferenceCache;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.cas.param.services.ParamModels;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import ph.com.guanzongroup.cas.invx.services.InvModels;
import ph.com.guanzongroup.cas.param.model.Model_Branch;
import org.json.simple.JSONObject;

public class Model_Inv_Serial_Ledger extends Model {
    //poInventorySerial/poBranch are intentionally NOT constructed in initialize() - see their
    //accessors below, which build them lazily on first access so opening this record never
    //touches those tables.
    private Model_Inv_Serial poInventorySerial;
    private Model_Branch poBranch;

    @Override
    public void initialize() {
        try {
            poEntity = MiscUtil.xml2ResultSet(System.getProperty("sys.default.path.metadata") + XML, getTable());

            poEntity.last();
            poEntity.moveToInsertRow();

            MiscUtil.initRowSet(poEntity);

            //assign default values
            poEntity.updateString("cSoldStat", RecordStatus.INACTIVE);
            //end - assign default values

             poEntity.insertRow();
            poEntity.moveToCurrentRow();

            poEntity.absolute(1);

            ID = "sSerialID";
            ID2 = "sBranchCd";
            ID3 = "sSourceCd";
            ID4 = "sSourceNo";

            pnEditMode = EditMode.UNKNOWN;
        } catch (SQLException e) {
            Models.initFailed(logwrapr, getClass(), e);
        }
    }

    public JSONObject setSerialId(String serialId) {
        return setValue("sSerialID", serialId);
    }

    public String getSerialId() {
        return (String) getValue("sSerialID");
    }

    public JSONObject setBranchCode(String branchCode) {
        return setValue("sBranchCd", branchCode);
    }

    public String getBranchCode() {
        return (String) getValue("sBranchCd");
    }

    public JSONObject setLedgerNo(int ledgerNo) {
        return setValue("nLedgerNo", ledgerNo);
    }

    public int getLedgerNo() {
        return (int) getValue("nLedgerNo");
    }

    public JSONObject setTransactionDate(Date transactionDate) {
        return setValue("dTransact", transactionDate);
    }

    public Date getTransactionDate() {
        return (Date) getValue("dTransact");
    }
    
    public JSONObject setSourceCode(String sourceCode) {
        return setValue("sSourceCd", sourceCode);
    }

    public String getSourceCode() {
        return (String) getValue("sSourceCd");
    }
    
    public JSONObject setSourceNo(String sourceNo) {
        return setValue("sSourceNo", sourceNo);
    }

    public String getSourceNo() {
        return (String) getValue("sSourceNo");
    }

    public JSONObject setSoldStatus(String soldStatus) {
        return setValue("cSoldStat", soldStatus);
    }

    public String getSoldStatus() {
        return (String) getValue("cSoldStat");
    }

    public JSONObject setLocation(String location) {
        return setValue("cLocation", location);
    }

    public String getLocation() {
        return (String) getValue("cLocation");
    }

    public JSONObject setModifiedDate(Date modifiedDate) {
        return setValue("dModified", modifiedDate);
    }

    public Date getModifiedDate() {
        return (Date) getValue("dModified");
    }

    @Override
    public String getNextCode() {
        return "";
    }
    
    public Model_Inv_Serial InventorySerial() throws SQLException, GuanzonException{
        if (poInventorySerial == null) {
            poInventorySerial = new InvModels(poGRider).InventorySerial();
        }

        if (!"".equals((String) getValue("sSerialID"))) {
            if (poInventorySerial.getEditMode() == EditMode.READY
                    && poInventorySerial.getStockId().equals((String) getValue("sSerialID"))) {
                return poInventorySerial;
            } else {
                poJSON = poInventorySerial.openRecord((String) getValue("sSerialID"));

                if ("success".equals((String) poJSON.get("result"))) {
                    return poInventorySerial;
                } else {
                    poInventorySerial.initialize();
                    return poInventorySerial;
                }
            }
        } else {
            poInventorySerial.initialize();
            return poInventorySerial;
        }
    }
    public Model_Branch Branch() throws SQLException, GuanzonException{
        if (poBranch == null) {
            poBranch = new ParamModels(poGRider).Branch();
        }

        if (!"".equals((String) getValue("sBranchCd"))) {
            if (poBranch.getEditMode() == EditMode.READY
                    && poBranch.getBranchCode().equals((String) getValue("sBranchCd"))) {
                return poBranch;
            } else {
                if (ReferenceCache.tryLoad("Branch", (String) getValue("sBranchCd"), poBranch)) {
                    return poBranch;
                }

                poJSON = poBranch.openRecord((String) getValue("sBranchCd"));

                if ("success".equals((String) poJSON.get("result"))) {
                    ReferenceCache.store("Branch", (String) getValue("sBranchCd"), poBranch);
                    return poBranch;
                } else {
                    poBranch.initialize();
                    return poBranch;
                }
            }
        } else {
            poBranch.initialize();
            return poBranch;
        }
    }
}
