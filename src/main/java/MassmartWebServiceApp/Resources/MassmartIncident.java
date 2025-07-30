package MassmartWebServiceApp.Resources;

public class MassmartIncident {
    public String reporterName;
    public String reporterEmail;
    public String incidentName;
    public String orgGroupId;
    public String orgGroupName;

    public MassmartIncident(){};
    public MassmartIncident(String reporterName, String reporterEmail, String incidentName, String orgGroupId, String orgGroupName) {
        this.reporterName = reporterName;
        this.reporterEmail = reporterEmail;
        this.incidentName = incidentName;
        this.orgGroupId = orgGroupId;
        this.orgGroupName = orgGroupName;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getReporterEmail() {
        return reporterEmail;
    }

    public void setReporterEmail(String reporterEmail) {
        this.reporterEmail = reporterEmail;
    }

    public String getIncidentName() {
        return incidentName;
    }

    public void setIncidentName(String incidentName) {
        this.incidentName = incidentName;
    }

    public String getOrgGroupId() {
        return orgGroupId;
    }

    public void setOrgGroupId(String orgGroupId) {
        this.orgGroupId = orgGroupId;
    }

    public String getOrgGroupName() {
        return orgGroupName;
    }

    public void setOrgGroupName(String orgGroupName) {
        this.orgGroupName = orgGroupName;
    }
}
