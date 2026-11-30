package cemetery.model;

import java.time.LocalDate;

public class CremationRecord {
    private int cremationId;
    private String lastName, firstName, middleName, funeralHome, payorName, paymentStatus;
    private LocalDate dateOfBirth, dateOfDeath, dateOfCremation;

    // The getters and setters
    public int getCremationId() {
        return cremationId; }
    public void setCremationId(int v) {
        this.cremationId = v; }

    public String getLastName() {
        return lastName; }
    public void setLastName(String v) {
        this.lastName = v; }

    public String getFirstName() {
        return firstName; }
    public void setFirstName(String v) {
        this.firstName = v; }

    public String getMiddleName() {
        return middleName; }
    public void setMiddleName(String v) {
        this.middleName = v; }

    public LocalDate getDateOfBirth() {
        return dateOfBirth; }
    public void setDateOfBirth(LocalDate v) {
        this.dateOfBirth = v; }

    public LocalDate getDateOfDeath() {
        return dateOfDeath; }
    public void setDateOfDeath(LocalDate v) {
        this.dateOfDeath = v; }

    public LocalDate getDateOfCremation() {
        return dateOfCremation; }
    public void setDateOfCremation(LocalDate v) {
        this.dateOfCremation = v; }

    public String getFuneralHome() {
        return funeralHome; }
    public void setFuneralHome(String v) {
        this.funeralHome = v; }

    public String getPayorName() {
        return payorName; }
    public void setPayorName(String v) {
        this.payorName = v; }

    public String getPaymentStatus() {
        return paymentStatus; }
    public void setPaymentStatus(String v) {
        this.paymentStatus = v; }
}