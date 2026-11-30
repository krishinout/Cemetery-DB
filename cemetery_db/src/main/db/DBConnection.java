package cemetery.db;

import java.sql.*;
import java.util.*;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/cemetery_db";
    private static final String USER = "root";
    private static final String PASS = "@Con09296429075";

    /** Turns one ResultSet row into a model object. */
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]); // null -> SQL NULL
    }

    /** Runs a SELECT and maps every row. */
    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(mapper.map(rs));
                return list;
            }
        }
    }

    /** Runs an INSERT, UPDATE or DELETE. */
    public static int update(String sql, Object... params) throws SQLException {
        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }
}