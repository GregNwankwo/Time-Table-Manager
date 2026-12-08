import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.swing.table.TableModel;

// Writes a JTable's data to a real .xlsx file using only built-in Java.
// An .xlsx file is just a zip of small XML files, so no extra library is needed.
public class ExcelExporter {

    private static final String XML = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n";
    private static final String MAIN_NS = "http://schemas.openxmlformats.org/spreadsheetml/2006/main";
    private static final String REL_NS = "http://schemas.openxmlformats.org/package/2006/relationships";
    private static final String DOC_REL = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

    // cell style numbers, matching the order of <cellXfs> in STYLES
    private static final int BODY = 1;
    private static final int HEADER = 2;
    private static final int TITLE = 3;

    private static final String CONTENT_TYPES = XML
            + "<Types xmlns='http://schemas.openxmlformats.org/package/2006/content-types'>"
            + "<Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/>"
            + "<Default Extension='xml' ContentType='application/xml'/>"
            + "<Override PartName='/xl/workbook.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml'/>"
            + "<Override PartName='/xl/worksheets/sheet1.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml'/>"
            + "<Override PartName='/xl/styles.xml' ContentType='application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml'/>"
            + "</Types>";

    private static final String ROOT_RELS = XML
            + "<Relationships xmlns='" + REL_NS + "'>"
            + "<Relationship Id='rId1' Type='" + DOC_REL + "/officeDocument' Target='xl/workbook.xml'/>"
            + "</Relationships>";

    private static final String WORKBOOK = XML
            + "<workbook xmlns='" + MAIN_NS + "' xmlns:r='" + DOC_REL + "'>"
            + "<sheets><sheet name='Timetable' sheetId='1' r:id='rId1'/></sheets>"
            + "</workbook>";

    private static final String WORKBOOK_RELS = XML
            + "<Relationships xmlns='" + REL_NS + "'>"
            + "<Relationship Id='rId1' Type='" + DOC_REL + "/worksheet' Target='worksheets/sheet1.xml'/>"
            + "<Relationship Id='rId2' Type='" + DOC_REL + "/styles' Target='styles.xml'/>"
            + "</Relationships>";

    // Black and white only: plain/bold font, thin black borders, no fill colors.
    private static final String STYLES = XML
            + "<styleSheet xmlns='" + MAIN_NS + "'>"
            + "<fonts count='2'>"
            + "<font><sz val='11'/><name val='Calibri'/></font>"
            + "<font><b/><sz val='11'/><name val='Calibri'/></font>"
            + "</fonts>"
            + "<fills count='2'>"
            + "<fill><patternFill patternType='none'/></fill>"
            + "<fill><patternFill patternType='gray125'/></fill>"
            + "</fills>"
            + "<borders count='2'>"
            + "<border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border>"
            + "<left style='thin'><color auto='1'/></left>"
            + "<right style='thin'><color auto='1'/></right>"
            + "<top style='thin'><color auto='1'/></top>"
            + "<bottom style='thin'><color auto='1'/></bottom>"
            + "<diagonal/></border>"
            + "</borders>"
            + "<cellStyleXfs count='1'><xf numFmtId='0' fontId='0' fillId='0' borderId='0'/></cellStyleXfs>"
            + "<cellXfs count='4'>"
            + "<xf numFmtId='0' fontId='0' fillId='0' borderId='0' xfId='0'/>"
            + "<xf numFmtId='0' fontId='0' fillId='0' borderId='1' xfId='0' applyBorder='1' applyAlignment='1'>"
            + "<alignment vertical='top' wrapText='1'/></xf>"
            + "<xf numFmtId='0' fontId='1' fillId='0' borderId='1' xfId='0' applyFont='1' applyBorder='1' applyAlignment='1'>"
            + "<alignment vertical='top' wrapText='1'/></xf>"
            + "<xf numFmtId='0' fontId='1' fillId='0' borderId='0' xfId='0' applyFont='1'/>"
            + "</cellXfs>"
            + "<cellStyles count='1'><cellStyle name='Normal' xfId='0' builtinId='0'/></cellStyles>"
            + "</styleSheet>";

    public static void export(TableModel model, String title, File file) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            add(zip, "[Content_Types].xml", CONTENT_TYPES);
            add(zip, "_rels/.rels", ROOT_RELS);
            add(zip, "xl/workbook.xml", WORKBOOK);
            add(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS);
            add(zip, "xl/styles.xml", STYLES);
            add(zip, "xl/worksheets/sheet1.xml", sheet(model, title));
        }
    }

    private static String sheet(TableModel model, String title) {
        int cols = model.getColumnCount();
        StringBuilder sb = new StringBuilder(XML);
        sb.append("<worksheet xmlns='").append(MAIN_NS).append("'>");

        // column widths: first column (time) narrower than the rest
        sb.append("<cols><col min='1' max='1' width='22' customWidth='1'/>");
        if (cols > 1) {
            sb.append("<col min='2' max='").append(cols).append("' width='28' customWidth='1'/>");
        }
        sb.append("</cols>");

        sb.append("<sheetData>");
        sb.append("<row r='1'>").append(cell(0, 1, title, TITLE)).append("</row>");

        sb.append("<row r='3'>");
        for (int c = 0; c < cols; c++) {
            sb.append(cell(c, 3, model.getColumnName(c), HEADER));
        }
        sb.append("</row>");

        for (int r = 0; r < model.getRowCount(); r++) {
            int rowNumber = r + 4;
            sb.append("<row r='").append(rowNumber).append("'>");
            for (int c = 0; c < cols; c++) {
                Object value = model.getValueAt(r, c);
                sb.append(cell(c, rowNumber, value == null ? "" : value.toString(), BODY));
            }
            sb.append("</row>");
        }

        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }

    private static String cell(int col, int row, String text, int style) {
        return "<c r='" + colName(col) + row + "' s='" + style + "' t='inlineStr'>"
                + "<is><t xml:space='preserve'>" + escape(text) + "</t></is></c>";
    }

    // 0 -> A, 1 -> B, ... 25 -> Z, 26 -> AA
    private static String colName(int index) {
        StringBuilder sb = new StringBuilder();
        for (int n = index; n >= 0; n = n / 26 - 1) {
            sb.insert(0, (char) ('A' + n % 26));
        }
        return sb.toString();
    }

    private static String escape(String text) {
        StringBuilder sb = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (ch == '&') {
                sb.append("&amp;");
            } else if (ch == '<') {
                sb.append("&lt;");
            } else if (ch == '>') {
                sb.append("&gt;");
            } else if (ch >= 32 || ch == '\t' || ch == '\n' || ch == '\r') {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static void add(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
