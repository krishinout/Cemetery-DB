package cemetery.dao;

import cemetery.db.DBConnection;
import cemetery.model.CremationRecord;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class CremationDAO {

    private static CremationRecord map(ResultSet rs) throws SQLException {
        CremationRecord r = new CremationRecord();
        r.setCremationId(rs.getInt("cremation_id"));
        r.setLastName(rs.getString("deceased_last_name"));
        r.setFirstName(rs.getString("deceased_first_name"));
        r.setMiddleName(rs.getString("deceased_middle_name"));
        r.setDateOfBirth(rs.getObject("date_of_birth", LocalDate.class));
        r.setDateOfDeath(rs.getObject("date_of_death", LocalDate.class));
        r.setDateOfCremation(rs.getObject("date_of_cremation", LocalDate.class));
        r.setFuneralHome(rs.getString("funeral_home"));
        r.setPayorName(rs.getString("payor_name"));
        r.setPaymentStatus(rs.getString("payment_status"));
        return r;
    }

    // ---- Filters from the proposal ----
    public List<CremationRecord> findAll() throws SQLException {
        return DBConnection.query("SELECT * FROM cremation_records ORDER BY date_of_cremation", CremationDAO::map);
    }

    public List<CremationRecord> findByMonthYear(int month, int year) throws SQLException {
        return DBConnection.query("SELECT * FROM cremation_records "
                        + "WHERE MONTH(date_of_cremation)=? AND YEAR(date_of_cremation)=? ORDER BY date_of_cremation",
                CremationDAO::map, month, year);
    }

    public List<CremationRecord> findByFuneralHome(String home) throws SQLException {
        return DBConnection.query("SELECT * FROM cremation_records WHERE funeral_home=? ORDER BY date_of_cremation",
                CremationDAO::map, home);
    }

    public List<CremationRecord> findByPaymentStatus(String status) throws SQLException {
        return DBConnection.query("SELECT * FROM cremation_records WHERE payment_status=? ORDER BY date_of_cremation",
                CremationDAO::map, status);
    }

    // ---- Add / edit / delete ----
    private Object[] values(CremationRecord r) {
        return new Object[] { r.getLastName(), r.getFirstName(), r.getMiddleName(), r.getDateOfBirth(),
                r.getDateOfDeath(), r.getDateOfCremation(), r.getFuneralHome(), r.getPayorName(), r.getPaymentStatus() };
    }

    public void insert(CremationRecord r) throws SQLException {
        DBConnection.update("INSERT INTO cremation_records (deceased_last_name, deceased_first_name, "
                + "deceased_middle_name, date_of_birth, date_of_death, date_of_cremation, funeral_home, "
                + "payor_name, payment_status) VALUES (?,?,?,?,?,?,?,?,?)", values(r));
    }

    public void update(CremationRecord r) throws SQLException {
        Object[] v = Arrays.copyOf(values(r), 10);
        v[9] = r.getCremationId();
        DBConnection.update("UPDATE cremation_records SET deceased_last_name=?, deceased_first_name=?, "
                + "deceased_middle_name=?, date_of_birth=?, date_of_death=?, date_of_cremation=?, funeral_home=?, "
                + "payor_name=?, payment_status=? WHERE cremation_id=?", v);
    }

    public void delete(int id) throws SQLException {
        DBConnection.update("DELETE FROM cremation_records WHERE cremation_id=?", id);
    }
    
    public List<String> distinctFuneralHomes() throws SQLException {
        return DBConnection.query("SELECT DISTINCT funeral_home FROM cremation_records "
                + "ORDER BY funeral_home", rs -> rs.getString(1));
    }
}