package ec.edu.espe.bookstoreapp.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;

public final class CsvReportFile implements AutoCloseable {
    private static final CSVFormat EXCEL_SEMICOLON_FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setQuote('"')
            .setQuoteMode(QuoteMode.ALL_NON_NULL)
            .setRecordSeparator("\r\n")
            .build();

    private final Path path;
    private final CSVPrinter printer;

    private CsvReportFile(Path path, CSVPrinter printer) {
        this.path = path;
        this.printer = printer;
    }

    public static CsvReportFile create(Path directory, String prefix) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(prefix + ReportFormat.fileTimestamp() + ".csv");

        BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
        try {
            writer.write('\uFEFF');
            writer.write("sep=;");
            writer.newLine();
            return new CsvReportFile(file, new CSVPrinter(writer, EXCEL_SEMICOLON_FORMAT));
        } catch (IOException | RuntimeException ex) {
            writer.close();
            throw ex;
        }
    }

    public CSVPrinter printer() {
        return printer;
    }

    public Path path() {
        return path;
    }

    @Override
    public void close() throws IOException {
        printer.close();
    }
}
