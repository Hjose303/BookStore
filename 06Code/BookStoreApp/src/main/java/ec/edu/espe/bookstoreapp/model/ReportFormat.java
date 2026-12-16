package ec.edu.espe.bookstoreapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ReportFormat {
    private static final DateTimeFormatter FILE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReportFormat() {
    }

    public static String fileTimestamp() {
        return LocalDateTime.now().format(FILE_FORMAT);
    }

    public static String displayTimestamp() {
        return LocalDateTime.now().format(DISPLAY_FORMAT);
    }

    private static final DateTimeFormatter PERIOD_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Texto del periodo del reporte: "Periodo: 01/12/2026 al 15/12/2026", "desde ...", "hasta ..." o todo el historial. */
    public static String period(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            LocalDate swap = from;
            from = to;
            to = swap;
        }
        if (from == null && to == null) {
            return "Periodo: todo el historial";
        }
        if (from == null) {
            return "Periodo: hasta el " + to.format(PERIOD_FORMAT);
        }
        if (to == null) {
            return "Periodo: desde el " + from.format(PERIOD_FORMAT);
        }
        return "Periodo: " + from.format(PERIOD_FORMAT) + " al " + to.format(PERIOD_FORMAT);
    }

    public static String money(float value) {
        return String.format(Locale.US, "%.2f", value);
    }

    public static String fit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    public static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (char c : value.toCharArray()) {
            sb.append((c >= 32 && c <= 255) ? c : '?');
        }
        return sb.toString();
    }

    public static String productType(Product product) {
        if (product instanceof Book) {
            return "Libro";
        }
        if (product instanceof Journal) {
            return "Revista";
        }
        return product != null ? "Producto" : "Desconocido";
    }
}
