package cemetery.dao;

import cemetery.db.DBConnection;
import cemetery.model.ReportRow;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class ReportDAO {

    private static ReportRow map(ResultSet rs) throws SQLException {
        ReportRow r = new ReportRow();
        r.setRecordType(rs.getString("record_type"));
        r.setRecordId(rs.getInt("record_id"));
        r.setDeceased(rs.getString("deceased"));
        r.setRevenue(rs.getBigDecimal("revenue"));
        return r;
    }

    /** Cemetery Revenue Report: payments collected in the given month, per burial / cremation. */
    public List<ReportRow> revenueFor(int year, int month) throws SQLException {
        String sql =
                "SELECT 'Burial' AS record_type, b.burial_id AS record_id, "
                        + "  CONCAT(b.deceased_last_name, ', ', b.deceased_first_name) AS deceased, "
                        + "  COALESCE(SUM(p.payment_amount), 0) AS revenue "
                        + "FROM burial_records b JOIN payment_records p ON p.burial_id = b.burial_id "
                        + "WHERE YEAR(p.payment_date)=? AND MONTH(p.payment_date)=? "
                        + "GROUP BY b.burial_id, b.deceased_last_name, b.deceased_first_name "
                        + "UNION ALL "
                        + "SELECT 'Cremation', c.cremation_id, "
                        + "  CONCAT(c.deceased_last_name, ', ', c.deceased_first_name), "
                        + "  COALESCE(SUM(p.payment_amount), 0) "
                        + "FROM cremation_records c JOIN payment_records p ON p.cremation_id = c.cremation_id "
                        + "WHERE YEAR(p.payment_date)=? AND MONTH(p.payment_date)=? "
                        + "GROUP BY c.cremation_id, c.deceased_last_name, c.deceased_first_name "
                        + "ORDER BY record_type, record_id";
        return DBConnection.query(sql, ReportDAO::map, year, month, year, month);
    }

    public static BigDecimal total(List<ReportRow> rows) {
        return rows.stream()
                .map(ReportRow::getRevenue)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
