package ec.edu.espe.bookstoreapp.model;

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
