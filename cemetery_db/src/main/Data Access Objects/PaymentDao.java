package cemetery.dao;

import cemetery.db.DBConnection;
import cemetery.model.PaymentRecord;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PaymentDAO {

    private static PaymentRecord map(ResultSet rs) throws SQLException {
        PaymentRecord r = new PaymentRecord();
        r.setPaymentId(rs.getInt("payment_id"));
        r.setPayorName(rs.getString("payor_name"));
        r.setPaymentDate(rs.getObject("payment_date", LocalDate.class));
        r.setAmount(rs.getBigDecimal("payment_amount"));
        r.setPaymentType(rs.getString("payment_type"));
        r.setBurialId(rs.getObject("burial_id", Integer.class));       // null stays null
        r.setCremationId(rs.getObject("cremation_id", Integer.class));
        return r;
    }

    // ---- Filters from the proposal ----
    public List<PaymentRecord> findAll() throws SQLException {
        return DBConnection.query("SELECT * FROM payment_records ORDER BY payment_date", PaymentDAO::map);
    }

    public List<PaymentRecord> findByMonthYear(int month, int year) throws SQLException {
        return DBConnection.query("SELECT * FROM payment_records "
                        + "WHERE MONTH(payment_date)=? AND YEAR(payment_date)=? ORDER BY payment_date",
                PaymentDAO::map, month, year);
    }

    public List<PaymentRecord> findByType(String type) throws SQLException {
        return DBConnection.query("SELECT * FROM payment_records WHERE payment_type=? ORDER BY payment_date",
                PaymentDAO::map, type);
    }

    // ---- Add / edit / delete ----
    private Object[] values(PaymentRecord r) {
        return new Object[] { r.getPayorName(), r.getPaymentDate(), r.getAmount(),
                r.getPaymentType(), r.getBurialId(), r.getCremationId() };
    }

    public void insert(PaymentRecord r) throws SQLException {
        DBConnection.update("INSERT INTO payment_records (payor_name, payment_date, payment_amount, "
                + "payment_type, burial_id, cremation_id) VALUES (?,?,?,?,?,?)", values(r));
    }

    public void update(PaymentRecord r) throws SQLException {
        Object[] v = Arrays.copyOf(values(r), 7);
        v[6] = r.getPaymentId();
        DBConnection.update("UPDATE payment_records SET payor_name=?, payment_date=?, payment_amount=?, "
                + "payment_type=?, burial_id=?, cremation_id=? WHERE payment_id=?", v);
    }

    public void delete(int id) throws SQLException {
        DBConnection.update("DELETE FROM payment_records WHERE payment_id=?", id);
    }
}