import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.TableModel;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

// Writes a JTable's data to a black and white landscape PDF.
public class PdfExporter {

    private static final float MARGIN = 30;
    private static final float FONT_SIZE = 9;
    private static final float LEADING = 11;
    private static final float PAD = 4;

    public static void export(TableModel model, String title, File file) throws IOException {
        PDRectangle page = new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth());
        PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

        int cols = model.getColumnCount();
        float usable = page.getWidth() - 2 * MARGIN;
        float firstWidth = 110;
        float otherWidth = (usable - firstWidth) / (cols - 1);
        float[] widths = new float[cols];
        for (int c = 0; c < cols; c++) {
            widths[c] = (c == 0) ? firstWidth : otherWidth;
        }

        String[] header = new String[cols];
        for (int c = 0; c < cols; c++) {
            header[c] = model.getColumnName(c);
        }

        try (PDDocument doc = new PDDocument()) {
            PDPageContentStream cs = null;
            float y = 0;

            for (int r = 0; r < model.getRowCount(); r++) {
                String[] row = new String[cols];
                for (int c = 0; c < cols; c++) {
                    Object value = model.getValueAt(r, c);
                    row[c] = (value == null) ? "" : value.toString();
                }

                float height = rowHeight(row, widths, font);
                if (cs == null || y - height < MARGIN) {
                    if (cs != null) {
                        cs.close();
                    }
                    PDPage newPage = new PDPage(page);
                    doc.addPage(newPage);
                    cs = new PDPageContentStream(doc, newPage);

                    cs.beginText();
                    cs.setFont(bold, 14);
                    cs.newLineAtOffset(MARGIN, page.getHeight() - MARGIN - 10);
                    cs.showText(clean(title));
                    cs.endText();

                    y = page.getHeight() - MARGIN - 30;
                    y -= drawRow(cs, y, header, widths, bold);
                }
                y -= drawRow(cs, y, row, widths, font);
            }

            if (cs != null) {
                cs.close();
            }
            doc.save(file);
        }
    }

    private static float rowHeight(String[] texts, float[] widths, PDType1Font font) throws IOException {
        int maxLines = 1;
        for (int c = 0; c < texts.length; c++) {
            maxLines = Math.max(maxLines, wrap(texts[c], font, widths[c] - 2 * PAD).size());
        }
        return maxLines * LEADING + 2 * PAD;
    }

    // Draws one row of bordered cells with its top edge at 'top'. Returns the row height.
    private static float drawRow(PDPageContentStream cs, float top, String[] texts,
                                 float[] widths, PDType1Font font) throws IOException {
        float height = rowHeight(texts, widths, font);
        float x = MARGIN;
        for (int c = 0; c < texts.length; c++) {
            cs.addRect(x, top - height, widths[c], height);
            cs.stroke();

            cs.beginText();
            cs.setFont(font, FONT_SIZE);
            cs.newLineAtOffset(x + PAD, top - PAD - FONT_SIZE);
            for (String line : wrap(texts[c], font, widths[c] - 2 * PAD)) {
                cs.showText(line);
                cs.newLineAtOffset(0, -LEADING);
            }
            cs.endText();

            x += widths[c];
        }
        return height;
    }

    // Splits text into lines that fit inside maxWidth.
    private static List<String> wrap(String text, PDType1Font font, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        String current = "";
        for (String word : clean(text).split(" ")) {
            String attempt = current.isEmpty() ? word : current + " " + word;
            if (font.getStringWidth(attempt) / 1000 * FONT_SIZE <= maxWidth || current.isEmpty()) {
                current = attempt;
            } else {
                lines.add(current);
                current = word;
            }
        }
        lines.add(current);
        return lines;
    }

    // The standard PDF fonts only support basic Latin characters.
    private static String clean(String text) {
        StringBuilder sb = new StringBuilder();
        for (char ch : text.toCharArray()) {
            sb.append((ch >= 32 && ch < 256) ? ch : '?');
        }
        return sb.toString();
    }
}
