package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 *
 * @author Dennis Noboa, 404 Founders, @ESPE
 */
public class Customer {
    private static int idCurrent = 1;
    private int idCustomer;
    private String name;
    private ArrayList<LocalDate> visitHistory;

    public Customer() {
        this.idCustomer = idCurrent++;
        this.visitHistory = new ArrayList<>();
    }

    public Customer(String name) {
        this.idCustomer = idCurrent++;
        this.name = name;
        this.visitHistory = new ArrayList<>();
    }

    public void addVisitDate(LocalDate date) {
        if (date != null) {
            visitHistory.add(date);
        }
    }

    public void addVisit(LocalDate date) {
        addVisitDate(date);
    }

    public String getClientFrequency() {
        int totalVisits = visitHistory.size();
        if (totalVisits > 10) {
            return "Frecuente";
        } else if (totalVisits > 3) {
            return "Regular";
        } else {
            return "Ocasional";
        }
    }

    public static int getIdCurrent() {
        return idCurrent;
    }

    public static void setIdCurrent(int idCurrent) {
        Customer.idCurrent = idCurrent;
    }

    public int getIdCustomer() {
        return idCustomer;
    }

    public void setIdCustomer(int idCustomer) {
        this.idCustomer = idCustomer;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ArrayList<LocalDate> getVisitHistory() {
        return visitHistory;
    }

    public void setVisitHistory(ArrayList<LocalDate> visitHistory) {
        this.visitHistory = visitHistory != null ? visitHistory : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Customer{"
                + "idCustomer=" + idCustomer
                + ", name='" + name + '\''
                + ", visitHistory=" + visitHistory
                + '}';
    }
}