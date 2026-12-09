package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;

public interface IReportable {
    public void  generateReport(LocalDate startDate, LocalDate endDate);
}
