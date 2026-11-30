package cemetery.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentRecord {
    private int paymentId;
    private String payorName, paymentType;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private Integer burialId, cremationId;   // Integer, not int: exactly one of these is null

    public int getPaymentId() {
        return paymentId; }
    public void setPaymentId(int v) {
        this.paymentId = v; }

    public String getPayorName() {
        return payorName; }
    public void setPayorName(String v) {
        this.payorName = v; }

    public LocalDate getPaymentDate() {
        return paymentDate; }
    public void setPaymentDate(LocalDate v) {
        this.paymentDate = v; }

    public BigDecimal getAmount() {
        return amount; }
    public void setAmount(BigDecimal v) {
        this.amount = v; }

    public String getPaymentType() {
        return paymentType; }
    public void setPaymentType(String v) {
        this.paymentType = v; }

    public Integer getBurialId() {
        return burialId; }
    public void setBurialId(Integer v) {
        this.burialId = v; }

    public Integer getCremationId() {
        return cremationId; }
    public void setCremationId(Integer v) {
        this.cremationId = v; }
}