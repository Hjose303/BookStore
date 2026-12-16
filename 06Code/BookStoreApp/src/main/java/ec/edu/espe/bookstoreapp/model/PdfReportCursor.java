package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

final class PdfReportCursor {
    static final PDRectangle LANDSCAPE = new PDRectangle(
            PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
    static final float MARGIN = 40f;
    static final float LINE = 15f;

    private final PDDocument document;
    private final String title;
    private final String subtitle;
    private final String[] headers;
    private final float[] columnX;
    private PDPageContentStream out;
    float y;

    PdfReportCursor(PDDocument document, String title, String[] headers, float[] columnX) {
        this(document, title, null, headers, columnX);
    }

    PdfReportCursor(PDDocument document, String title, String subtitle, String[] headers, float[] columnX) {
        this.document = document;
        this.title = title;
        this.subtitle = subtitle;
        this.headers = headers;
        this.columnX = columnX;
    }

    void newPage(boolean first) throws IOException {
        close();
        PDPage page = new PDPage(LANDSCAPE);
        document.addPage(page);
        out = new PDPageContentStream(document, page);
        y = page.getMediaBox().getHeight() - MARGIN;

        if (first) {
            text(PdfSupport.FONT_BOLD, 16, MARGIN, title);
            y -= LINE * 1.3f;
            if (subtitle != null && !subtitle.isBlank()) {
                text(PdfSupport.FONT_BOLD, 11, MARGIN, subtitle);
                y -= LINE * 1.2f;
            }
            text(PdfSupport.FONT, 9, MARGIN, "Generado: " + ReportFormat.displayTimestamp());
            y -= LINE * 1.8f;
        }
        row(PdfSupport.FONT_BOLD, headers);
        y += LINE - 4;
        line();
        y -= LINE;
    }

    void row(PDType1Font font, String[] cells) throws IOException {
        for (int i = 0; i < cells.length; i++) {
            text(font, 9, columnX[i], cells[i]);
        }
        y -= LINE;
    }

    void text(PDType1Font font, float size, float x, String value) throws IOException {
        PdfSupport.text(out, font, size, x, y, value);
    }

    void line() throws IOException {
        PdfSupport.line(out, MARGIN, LANDSCAPE.getWidth() - MARGIN, y);
    }

    void close() throws IOException {
        if (out != null) {
            out.close();
            out = null;
        }
    }
}
