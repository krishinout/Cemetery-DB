package cemetery.model;

import java.math.BigDecimal;

public class ReportRow {
    private String recordType, deceased;   // "Burial" or "Cremation"
    private int recordId;
    private BigDecimal revenue;

    public String getRecordType() {
        return recordType; }
    public void setRecordType(String v) {
        this.recordType = v; }

    public int getRecordId() {
        return recordId; }
    public void setRecordId(int v) {
        this.recordId = v; }

    public String getDeceased() {
        return deceased; }
    public void setDeceased(String v) {
        this.deceased = v; }

    public BigDecimal getRevenue() {
        return revenue; }
    public void setRevenue(BigDecimal v) {
        this.revenue = v; }
}