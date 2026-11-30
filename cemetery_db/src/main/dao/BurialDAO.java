package cemetery.dao;

import cemetery.db.DBConnection;
import cemetery.model.BurialRecord;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class BurialDAO {

    private static BurialRecord map(ResultSet rs) throws SQLException {
        BurialRecord r = new BurialRecord();
        r.setBurialId(rs.getInt("burial_id"));
        r.setLastName(rs.getString("deceased_last_name"));
        r.setFirstName(rs.getString("deceased_first_name"));
        r.setMiddleName(rs.getString("deceased_middle_name"));
        r.setDateOfBirth(rs.getObject("date_of_birth", LocalDate.class));
        r.setDateOfDeath(rs.getObject("date_of_death", LocalDate.class));
        r.setDateOfBurial(rs.getObject("date_of_burial", LocalDate.class));
        r.setBurialType(rs.getString("burial_type"));
        r.setLotNumber(rs.getString("lot_number"));
        r.setSection(rs.getString("section"));
        r.setApartmentUnit(rs.getString("apartment_unit"));
        r.setPayorName(rs.getString("payor_name"));
        r.setPaymentStatus(rs.getString("payment_status"));
        return r;
    }

    public List<BurialRecord> findAll() throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records ORDER BY date_of_burial", BurialDAO::map);
    }

    public List<BurialRecord> findByMonthYear(int month, int year) throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records "
                        + "WHERE MONTH(date_of_burial)=? AND YEAR(date_of_burial)=? ORDER BY date_of_burial",
                BurialDAO::map, month, year);
    }

    public List<BurialRecord> findByUnitSection(String unit, String section) throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records WHERE burial_type='Apartment' "
                        + "AND (? IS NULL OR apartment_unit=?) AND (? IS NULL OR section=?) ORDER BY section, apartment_unit",
                BurialDAO::map, unit, unit, section, section);
    }

    /** Case-insensitive partial match on section (works for any burial type). */
    public List<BurialRecord> findBySection(String section) throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records WHERE section LIKE ? ORDER BY date_of_burial",
                BurialDAO::map, "%" + section + "%");
    }

    public List<BurialRecord> findByType(String type) throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records WHERE burial_type=? ORDER BY date_of_burial",
                BurialDAO::map, type);
    }

    public List<BurialRecord> findByPaymentStatus(String status) throws SQLException {
        return DBConnection.query("SELECT * FROM burial_records WHERE payment_status=? ORDER BY date_of_burial",
                BurialDAO::map, status);
    }

    private Object[] values(BurialRecord r) {
        return new Object[] { r.getLastName(), r.getFirstName(), r.getMiddleName(), r.getDateOfBirth(),
                r.getDateOfDeath(), r.getDateOfBurial(), r.getBurialType(), r.getLotNumber(), r.getSection(),
                r.getApartmentUnit(), r.getPayorName(), r.getPaymentStatus() };
    }

    public void insert(BurialRecord r) throws SQLException {
        DBConnection.update("INSERT INTO burial_records (deceased_last_name, deceased_first_name, "
                + "deceased_middle_name, date_of_birth, date_of_death, date_of_burial, burial_type, lot_number, "
                + "section, apartment_unit, payor_name, payment_status) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)", values(r));
    }

    public void update(BurialRecord r) throws SQLException {
        Object[] v = Arrays.copyOf(values(r), 13);
        v[12] = r.getBurialId();
        DBConnection.update("UPDATE burial_records SET deceased_last_name=?, deceased_first_name=?, "
                + "deceased_middle_name=?, date_of_birth=?, date_of_death=?, date_of_burial=?, burial_type=?, "
                + "lot_number=?, section=?, apartment_unit=?, payor_name=?, payment_status=? WHERE burial_id=?", v);
    }

    public void delete(int id) throws SQLException {
        DBConnection.update("DELETE FROM burial_records WHERE burial_id=?", id);
    }

    public List<String> distinctSections() throws SQLException {
        return DBConnection.query("SELECT DISTINCT section FROM burial_records "
                + "WHERE section IS NOT NULL ORDER BY section", rs -> rs.getString(1));
    }

    public List<String> distinctUnits() throws SQLException {
        return DBConnection.query("SELECT DISTINCT apartment_unit FROM burial_records "
                + "WHERE apartment_unit IS NOT NULL ORDER BY apartment_unit", rs -> rs.getString(1));
    }
}
