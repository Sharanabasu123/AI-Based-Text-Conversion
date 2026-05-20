package com.smartconverter.util;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.List;
import com.lowagie.text.ListItem;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

public class PDFGenerator {
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color PRIMARY_DARK = new Color(23, 73, 181);
    private static final Color TEXT = new Color(31, 41, 55);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color PANEL = new Color(240, 249, 255);
    private static final Color BORDER = new Color(191, 219, 254);

    public static byte[] generatePDFNotes(String sourceText) {
        return generatePDFNotes("Study Material", sourceText);
    }

    public static byte[] generatePDFNotes(String title, String sourceText) {
        Document document = new Document(PageSize.A4, 54, 54, 72, 64);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            writer.setPageEvent(new ProfessionalPageEvent());
            document.open();

            Font titlePageFont = new Font(Font.HELVETICA, 30, Font.BOLD, Color.WHITE);
            Font subtitlePageFont = new Font(Font.HELVETICA, 12, Font.NORMAL, Color.WHITE);
            Font h1Font = new Font(Font.HELVETICA, 18, Font.BOLD, PRIMARY_DARK);
            Font h2Font = new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY);
            Font bodyFont = new Font(Font.HELVETICA, 11, Font.NORMAL, TEXT);
            Font bulletFont = new Font(Font.HELVETICA, 10.5f, Font.NORMAL, TEXT);

            document.add(createTitlePanel(safeTitle(title), titlePageFont, subtitlePageFont));
            document.add(spacer(18));

            Paragraph intro = new Paragraph("Original User Content", h1Font);
            intro.setSpacingAfter(12);
            document.add(intro);

            addFormattedSource(document, sourceText, h1Font, h2Font, bodyFont, bulletFont);
            document.close();
        } catch (DocumentException e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    private static void addFormattedSource(Document document, String sourceText, Font h1Font, Font h2Font, Font bodyFont, Font bulletFont) throws DocumentException {
        String text = sourceText == null || sourceText.trim().isEmpty() ? "No content provided." : sourceText.replace("\r\n", "\n").replace('\r', '\n');
        StringBuilder paragraphBuffer = new StringBuilder();
        List activeBulletList = null;

        for (String rawLine : text.split("\n", -1)) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                flushParagraph(document, paragraphBuffer, bodyFont);
                activeBulletList = flushList(document, activeBulletList);
                continue;
            }

            if (isHeading(line)) {
                flushParagraph(document, paragraphBuffer, bodyFont);
                activeBulletList = flushList(document, activeBulletList);
                Paragraph heading = new Paragraph(cleanHeading(line), line.startsWith("# ") || isMajorHeading(line) ? h1Font : h2Font);
                heading.setSpacingBefore(12);
                heading.setSpacingAfter(8);
                document.add(heading);
            } else if (isBullet(line)) {
                flushParagraph(document, paragraphBuffer, bodyFont);
                if (activeBulletList == null) {
                    activeBulletList = new List(List.UNORDERED, 14);
                    activeBulletList.setIndentationLeft(18);
                }
                ListItem item = new ListItem(cleanBullet(line), bulletFont);
                item.setSpacingAfter(4);
                activeBulletList.add(item);
            } else {
                activeBulletList = flushList(document, activeBulletList);
                if (paragraphBuffer.length() > 0) {
                    paragraphBuffer.append(' ');
                }
                paragraphBuffer.append(line);
            }
        }

        flushParagraph(document, paragraphBuffer, bodyFont);
        flushList(document, activeBulletList);
    }

    private static void flushParagraph(Document document, StringBuilder paragraphBuffer, Font bodyFont) throws DocumentException {
        if (paragraphBuffer.length() == 0) {
            return;
        }
        Paragraph paragraph = new Paragraph(paragraphBuffer.toString(), bodyFont);
        paragraph.setAlignment(Element.ALIGN_JUSTIFIED);
        paragraph.setLeading(15f);
        paragraph.setSpacingAfter(10);
        document.add(paragraph);
        paragraphBuffer.setLength(0);
    }

    private static List flushList(Document document, List activeList) throws DocumentException {
        if (activeList != null && !activeList.isEmpty()) {
            document.add(activeList);
            document.add(spacer(6));
        }
        return null;
    }

    private static PdfPTable createTitlePanel(String title, Font titleFont, Font subtitleFont) throws DocumentException {
        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);

        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBackgroundColor(PRIMARY);
        cell.setPaddingTop(30);
        cell.setPaddingRight(28);
        cell.setPaddingBottom(30);
        cell.setPaddingLeft(28);

        Paragraph appName = new Paragraph("AI Based Content Transformer", titleFont);
        appName.setSpacingAfter(10);
        cell.addElement(appName);

        Paragraph documentTitle = new Paragraph(title, new Font(Font.HELVETICA, 17, Font.BOLD, Color.WHITE));
        documentTitle.setSpacingAfter(10);
        cell.addElement(documentTitle);

        String dateText = "Generated on " + new SimpleDateFormat("dd MMM yyyy").format(new Date());
        cell.addElement(new Paragraph("Complete study material generated from your original content", subtitleFont));
        cell.addElement(new Paragraph(dateText, subtitleFont));
        table.addCell(cell);

        return table;
    }

    private static Paragraph spacer(float height) {
        Paragraph paragraph = new Paragraph(new Chunk(" "));
        paragraph.setSpacingAfter(height);
        return paragraph;
    }

    private static boolean isHeading(String line) {
        return line.matches("^#{1,6}\\s+.+") || line.endsWith(":") || isMajorHeading(line);
    }

    private static boolean isMajorHeading(String line) {
        return line.length() <= 70 && line.equals(line.toUpperCase()) && line.matches(".*[A-Z].*");
    }

    private static boolean isBullet(String line) {
        return line.matches("^[-*•]\\s+.+") || line.matches("^\\d+[.)]\\s+.+");
    }

    private static String cleanHeading(String line) {
        return line.replaceFirst("^#{1,6}\\s+", "").replaceFirst(":$", "").trim();
    }

    private static String cleanBullet(String line) {
        return line.replaceFirst("^[-*•]\\s+", "").replaceFirst("^\\d+[.)]\\s+", "").trim();
    }

    private static String safeTitle(String title) {
        return title == null || title.trim().isEmpty() ? "Study Material" : title.trim();
    }

    private static class ProfessionalPageEvent extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            Rectangle page = document.getPageSize();
            float left = document.left() - 18;
            float bottom = document.bottom() - 18;
            float width = page.getWidth() - document.leftMargin() - document.rightMargin() + 36;
            float height = page.getHeight() - document.topMargin() - document.bottomMargin() + 36;

            canvas.saveState();
            canvas.setColorStroke(BORDER);
            canvas.setLineWidth(1.1f);
            canvas.rectangle(left, bottom, width, height);
            canvas.stroke();

            canvas.setColorFill(PANEL);
            canvas.rectangle(document.left(), page.getHeight() - 45, page.getWidth() - document.leftMargin() - document.rightMargin(), 3);
            canvas.fill();

            try {
                BaseFont baseFont = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
                canvas.beginText();
                canvas.setColorFill(MUTED);
                canvas.setFontAndSize(baseFont, 9);
                canvas.showTextAligned(Element.ALIGN_LEFT, "Generated by Smart Content Converter", document.left(), document.bottom() - 32, 0);
                canvas.showTextAligned(Element.ALIGN_RIGHT, "Page " + writer.getPageNumber(), document.right(), document.bottom() - 32, 0);
                canvas.endText();
            } catch (Exception ignored) {
                // Page footer is helpful, but generation should not fail because of font setup.
            }
            canvas.restoreState();
        }
    }
}
