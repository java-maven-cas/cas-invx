package ph.com.guanzongroup.cas.invx;

import static org.junit.Assert.assertEquals;

import org.json.simple.JSONObject;
import org.junit.Test;

/** APR-0019 (user test 2026-12-24, MP-03 / SP-03 / FD-03 / AP-03): a picked item opens with its own industry. */
public class PickedIndustryTest {

    private static JSONObject row(String fsIndustry) {
        JSONObject loRow = new JSONObject();
        loRow.put("sStockIDx", "M001ZZ000001");
        loRow.put("sIndstCdx", fsIndustry);
        loRow.put("xBranchCd", "M001");
        return loRow;
    }

    @Test
    public void theItemsIndustryWinsOverTheLoginIndustry() {
        assertEquals("00", InvMaster.pickedIndustry(row("00"), "09"));
        assertEquals("11", InvMaster.pickedIndustry(row("11"), ""));
        assertEquals("09", InvMaster.pickedIndustry(row("09"), "09"));
    }

    @Test
    public void theLoginIndustryIsUsedWhenTheRowHasNone() {
        assertEquals("09", InvMaster.pickedIndustry(row(null), "09"));
        assertEquals("09", InvMaster.pickedIndustry(row(" "), "09"));
        assertEquals("09", InvMaster.pickedIndustry(null, "09"));
    }
}
