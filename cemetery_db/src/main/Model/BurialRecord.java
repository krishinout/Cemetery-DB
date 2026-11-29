package cemetery.model;

import java.time.LocalDate;

public class BurialRecord {
    private int burialId;
    private String lastName, firstName, middleName, burialType;
    private String lotNumber, section, apartmentUnit, payorName, paymentStatus;
    private LocalDate dateOfBirth, dateOfDeath, dateOfBurial;   // dateOfBirth may be null

    public int getBurialId() {
        return burialId; }
    public void setBurialId(int v) {
        this.burialId = v; }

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

    public LocalDate getDateOfBurial() {
        return dateOfBurial; }
    public void setDateOfBurial(LocalDate v) {
        this.dateOfBurial = v; }

    public String getBurialType() {
        return burialType; }
    public void setBurialType(String v) {
        this.burialType = v; }

    public String getLotNumber() {
        return lotNumber; }
    public void setLotNumber(String v) {
        this.lotNumber = v; }

    public String getSection() {
        return section; }
    public void setSection(String v) {
        this.section = v; }

    public String getApartmentUnit() {
        return apartmentUnit; }
    public void setApartmentUnit(String v) {
        this.apartmentUnit = v; }

    public String getPayorName() {
        return payorName; }
    public void setPayorName(String v) {
        this.payorName = v; }

    public String getPaymentStatus() {
        return paymentStatus; }
    public void setPaymentStatus(String v) {
        this.paymentStatus = v; }
}