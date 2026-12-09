package ec.edu.espe.bookstoreapp.model;

import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public final class PdfSupport {
    public static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    public static final PDType1Font FONT_BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private PdfSupport() {
    }

    public static void text(PDPageContentStream out, PDType1Font font, float size, float x, float y, String value)
            throws IOException {
        out.beginText();
        out.setFont(font, size);
        out.newLineAtOffset(x, y);
        out.showText(ReportFormat.sanitize(value));
        out.endText();
    }

    public static void line(PDPageContentStream out, float fromX, float toX, float y) throws IOException {
        out.moveTo(fromX, y);
        out.lineTo(toX, y);
        out.stroke();
    }
}
