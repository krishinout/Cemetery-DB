package cemetery;

import cemetery.dao.*;
import cemetery.model.ReportRow;
import java.util.List;

/** Console test: run this to confirm the MySQL connection and every DAO work. */
public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Burials:    " + new BurialDAO().findAll().size());
        System.out.println("Cremations: " + new CremationDAO().findAll().size());
        System.out.println("Payments:   " + new PaymentDAO().findAll().size());

        List<ReportRow> rows = new ReportDAO().revenueFor(2027, 6);
        rows.forEach(r -> System.out.println(
                r.getRecordType() + " #" + r.getRecordId() + " " + r.getDeceased() + " -> " + r.getRevenue()));
        System.out.println("Total revenue: " + ReportDAO.total(rows));
    }
}