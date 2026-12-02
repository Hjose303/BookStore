
package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;

/**
 *
 * @author Nestor Olivo, 404 Founders, @ESPE
 */
public interface IReportable {
    public void  generateReport(LocalDate startDate, LocalDate endDate);
}
