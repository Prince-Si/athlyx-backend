package in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto;

import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.dashboard.DSADashboardResponse;
import in.co.princesingh.athlyx.personal_portfolio.career.learnings.dsa.dto.sheet.SheetResponse;

import java.util.List;

public class DSAWorkspaceResponse {

    private DSADashboardResponse dashboard;
    private List<SheetResponse> sheets;

    public DSAWorkspaceResponse() {
    }

    public DSAWorkspaceResponse(
            DSADashboardResponse dashboard,
            List<SheetResponse> sheets) {
        this.dashboard = dashboard;
        this.sheets = sheets;
    }

    public DSADashboardResponse getDashboard() {
        return dashboard;
    }

    public void setDashboard(DSADashboardResponse dashboard) {
        this.dashboard = dashboard;
    }

    public List<SheetResponse> getSheets() {
        return sheets;
    }

    public void setSheets(List<SheetResponse> sheets) {
        this.sheets = sheets;
    }
}
