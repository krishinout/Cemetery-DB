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
        r.setBurialId(rs.getObject("burial_id", Integer.class));
        r.setCremationId(rs.getObject("cremation_id", Integer.class));
        return r;
    }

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

    private Object[] values(PaymentRecord r) {
        return new Object[] { r.getPayorName(), r.getPaymentDate(), r.getAmount(),
                r.getPaymentType(), r.getBurialId(), r.getCremationId() };
    }

    /** Enforces the same rule as chk_payment_target, plus burial_type <-> payment_type match. */
    private void validateType(PaymentRecord r) throws SQLException {
        String type = r.getPaymentType();
        if (type == null) throw new SQLException("Payment type is required.");
        if (r.getAmount() == null || r.getAmount().signum() <= 0)
            throw new SQLException("Payment amount must be greater than 0.");

        if (type.equals("Cremation")) {
            if (r.getCremationId() == null)
                throw new SQLException("Cremation payment needs a Cremation ID.");
            if (r.getBurialId() != null)
                throw new SQLException("Cremation payment must NOT have a Burial ID.");

            List<Integer> found = DBConnection.query(
                    "SELECT 1 FROM cremation_records WHERE cremation_id=?",
                    rs -> rs.getInt(1), r.getCremationId());
            if (found.isEmpty())
                throw new SQLException("Cremation ID " + r.getCremationId() + " does not exist.");
        } else if (type.equals("Niche") || type.equals("Apartment")) {
            if (r.getBurialId() == null)
                throw new SQLException(type + " payment needs a Burial ID.");
            if (r.getCremationId() != null)
                throw new SQLException(type + " payment must NOT have a Cremation ID.");

            List<String> btypes = DBConnection.query(
                    "SELECT burial_type FROM burial_records WHERE burial_id=?",
                    rs -> rs.getString(1), r.getBurialId());
            if (btypes.isEmpty())
                throw new SQLException("Burial ID " + r.getBurialId() + " does not exist.");
            if (!btypes.get(0).equals(type))
                throw new SQLException("Payment type '" + type
                        + "' does not match burial type '" + btypes.get(0) + "'.");
        } else {
            throw new SQLException("Unknown payment type: " + type);
        }
    }

    public void insert(PaymentRecord r) throws SQLException {
        validateType(r);
        DBConnection.update("INSERT INTO payment_records (payor_name, payment_date, payment_amount, "
                + "payment_type, burial_id, cremation_id) VALUES (?,?,?,?,?,?)", values(r));
    }

    public void update(PaymentRecord r) throws SQLException {
        validateType(r);
        Object[] v = Arrays.copyOf(values(r), 7);
        v[6] = r.getPaymentId();
        DBConnection.update("UPDATE payment_records SET payor_name=?, payment_date=?, payment_amount=?, "
                + "payment_type=?, burial_id=?, cremation_id=? WHERE payment_id=?", v);
    }

    public void delete(int id) throws SQLException {
        DBConnection.update("DELETE FROM payment_records WHERE payment_id=?", id);
    }
}
