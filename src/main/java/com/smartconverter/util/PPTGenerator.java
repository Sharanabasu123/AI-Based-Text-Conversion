package com.smartconverter.util;

import com.smartconverter.model.Slide;
import org.apache.poi.sl.usermodel.PaintStyle;
import org.apache.poi.sl.usermodel.TextParagraph;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFAutoShape;
import org.apache.poi.xslf.usermodel.XSLFShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.apache.poi.xslf.usermodel.XSLFTextParagraph;
import org.apache.poi.xslf.usermodel.XSLFTextRun;
import org.apache.poi.xslf.usermodel.XSLFTextShape;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

public class PPTGenerator {
    // Modern color palette
    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color SECONDARY = new Color(14, 165, 233);
    private static final Color ACCENT1 = new Color(59, 130, 246);
    private static final Color ACCENT2 = new Color(147, 51, 234);
    private static final Color DARK = new Color(15, 23, 42);
    private static final Color TEXT = new Color(30, 41, 59);
    private static final Color MUTED = new Color(100, 116, 139);
    private static final Color PANEL = new Color(239, 246, 255);
    private static final Color LIGHT_BG = new Color(248, 250, 252);
    private static final Color SUCCESS = new Color(34, 197, 94);

    public static byte[] generatePPTFromContent(String sourceText, String preparedBy) {
        return generatePPT(ContentBuilder.buildSlides(sourceText), preparedBy);
    }

    public static byte[] generatePPT(List<Slide> slidesData, String preparedBy) {
        XMLSlideShow ppt = new XMLSlideShow();
        ppt.setPageSize(new Dimension(1280, 720));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            createTitleSlide(ppt, preparedBy);
            
            if (slidesData != null && !slidesData.isEmpty()) {
                createAgendaSlide(ppt, slidesData);
                
                int slideNumber = 1;
                for (Slide slideData : slidesData) {
                    createContentSlide(ppt, slideData, slideNumber++);
                }
            }
            
            createThankYouSlide(ppt);
            
            ppt.write(out);
            ppt.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    public static byte[] generatePPT(List<Slide> slidesData) {
        return generatePPT(slidesData, "AI Based Content Transformer User");
    }

    private static void createTitleSlide(XMLSlideShow ppt, String preparedBy) {
        XSLFSlide slide = ppt.createSlide();

        // Gradient background simulation with colored shapes
        XSLFAutoShape background = slide.createAutoShape();
        background.setAnchor(new Rectangle(0, 0, 1280, 720));
        background.setFillColor(new Color(255, 255, 255));
        background.setLineColor(new Color(255, 255, 255));

        // Top accent bar
        XSLFAutoShape topBar = slide.createAutoShape();
        topBar.setAnchor(new Rectangle(0, 0, 1280, 140));
        topBar.setFillColor(PRIMARY);
        topBar.setLineColor(PRIMARY);

        // Decorative shape
        XSLFAutoShape shape1 = slide.createAutoShape();
        shape1.setAnchor(new Rectangle(900, -100, 400, 400));
        shape1.setFillColor(SECONDARY);
        shape1.setLineColor(SECONDARY);

        XSLFAutoShape shape2 = slide.createAutoShape();
        shape2.setAnchor(new Rectangle(-80, 500, 350, 350));
        shape2.setFillColor(ACCENT2);
        shape2.setLineColor(ACCENT2);

        // Title label
        XSLFTextShape label = slide.createTextBox();
        label.setAnchor(new Rectangle(80, 20, 600, 40));
        setSingleRun(label, "AI BASED CONTENT TRANSFORMER", 18.0, Color.WHITE, true);

        // Main title
        XSLFTextShape title = slide.createTextBox();
        title.setAnchor(new Rectangle(80, 180, 900, 200));
        setSingleRun(title, "Professional Presentation", 58.0, DARK, true);

        // Subtitle
        XSLFTextShape subtitle = slide.createTextBox();
        subtitle.setAnchor(new Rectangle(80, 390, 800, 80));
        setSingleRun(subtitle, "Created from your educational content with structured insights and engaging design", 22.0, MUTED, false);

        // Prepared by
        XSLFTextShape prepared = slide.createTextBox();
        prepared.setAnchor(new Rectangle(80, 500, 700, 50));
        setSingleRun(prepared, "Prepared by: " + safeName(preparedBy), 20.0, PRIMARY, true);

        // Date
        XSLFTextShape date = slide.createTextBox();
        date.setAnchor(new Rectangle(80, 560, 400, 40));
        setSingleRun(date, java.time.LocalDate.now().toString(), 14.0, MUTED, false);
    }

    private static void createAgendaSlide(XMLSlideShow ppt, List<Slide> slidesData) {
        XSLFSlide slide = ppt.createSlide();

        // Background
        XSLFAutoShape background = slide.createAutoShape();
        background.setAnchor(new Rectangle(0, 0, 1280, 720));
        background.setFillColor(Color.WHITE);
        background.setLineColor(Color.WHITE);

        // Header bar
        XSLFAutoShape header = slide.createAutoShape();
        header.setAnchor(new Rectangle(0, 0, 1280, 86));
        header.setFillColor(PRIMARY);
        header.setLineColor(PRIMARY);

        // Title
        XSLFTextShape titleShape = slide.createTextBox();
        titleShape.setAnchor(new Rectangle(70, 22, 920, 52));
        setSingleRun(titleShape, "Agenda / Contents", 36.0, Color.WHITE, true);

        // Content box
        XSLFAutoShape contentBox = slide.createAutoShape();
        contentBox.setAnchor(new Rectangle(70, 130, 1140, 540));
        contentBox.setFillColor(PANEL);
        contentBox.setLineColor(new Color(191, 219, 254));

        // Agenda items
        XSLFTextShape agendaShape = slide.createTextBox();
        agendaShape.setAnchor(new Rectangle(120, 160, 1050, 480));

        int i = 1;
        for (Slide slide_item : slidesData) {
            XSLFTextParagraph paragraph = agendaShape.addNewTextParagraph();
            paragraph.setBullet(true);
            paragraph.setLeftMargin(30.0);
            paragraph.setSpaceAfter(14.0);
            
            XSLFTextRun run = paragraph.addNewTextRun();
            run.setText(slide_item.getTitle());
            run.setFontFamily("Aptos");
            run.setFontSize(26.0);
            run.setFontColor(TEXT);
            run.setBold(true);

            i++;
        }
    }

    private static void createContentSlide(XMLSlideShow ppt, Slide slideData, int slideNumber) {
        XSLFSlide slide = ppt.createSlide();

        // Background
        XSLFAutoShape background = slide.createAutoShape();
        background.setAnchor(new Rectangle(0, 0, 1280, 720));
        background.setFillColor(Color.WHITE);
        background.setLineColor(Color.WHITE);

        // Decorative side bar
        XSLFAutoShape sideBar = slide.createAutoShape();
        sideBar.setAnchor(new Rectangle(0, 0, 6, 720));
        sideBar.setFillColor(slideNumber % 2 == 0 ? SECONDARY : ACCENT2);
        sideBar.setLineColor(slideNumber % 2 == 0 ? SECONDARY : ACCENT2);

        // Header bar
        XSLFAutoShape header = slide.createAutoShape();
        header.setAnchor(new Rectangle(0, 0, 1280, 86));
        header.setFillColor(slideNumber % 2 == 0 ? ACCENT1 : ACCENT2);
        header.setLineColor(slideNumber % 2 == 0 ? ACCENT1 : ACCENT2);

        // Title
        XSLFTextShape titleShape = slide.createTextBox();
        titleShape.setAnchor(new Rectangle(70, 22, 1000, 52));
        setSingleRun(titleShape, slideData.getTitle(), 32.0, Color.WHITE, true);

        // Slide number
        XSLFTextShape numberShape = slide.createTextBox();
        numberShape.setAnchor(new Rectangle(1150, 24, 100, 40));
        setSingleRun(numberShape, String.format("%02d", slideNumber), 22.0, Color.WHITE, true);

        // Content panel
        XSLFAutoShape contentPanel = slide.createAutoShape();
        contentPanel.setAnchor(new Rectangle(70, 130, 1140, 540));
        contentPanel.setFillColor(PANEL);
        contentPanel.setLineColor(new Color(191, 219, 254));

        // Content text
        XSLFTextShape contentShape = slide.createTextBox();
        contentShape.setAnchor(new Rectangle(120, 160, 1050, 480));

        if (slideData.getBulletPoints() != null && !slideData.getBulletPoints().isEmpty()) {
            for (String bullet : slideData.getBulletPoints()) {
                XSLFTextParagraph paragraph = contentShape.addNewTextParagraph();
                paragraph.setBullet(true);
                paragraph.setLeftMargin(30.0);
                paragraph.setSpaceAfter(14.0);

                XSLFTextRun run = paragraph.addNewTextRun();
                run.setText(bullet);
                run.setFontFamily("Aptos");
                run.setFontSize(24.0);
                run.setFontColor(TEXT);
            }
        } else {
            XSLFTextParagraph paragraph = contentShape.addNewTextParagraph();
            XSLFTextRun run = paragraph.addNewTextRun();
            run.setText("No bullet points provided for this slide.");
            run.setFontFamily("Aptos");
            run.setFontSize(24.0);
            run.setFontColor(MUTED);
        }
    }

    private static void createThankYouSlide(XMLSlideShow ppt) {
        XSLFSlide slide = ppt.createSlide();

        // Background with accent
        XSLFAutoShape background = slide.createAutoShape();
        background.setAnchor(new Rectangle(0, 0, 1280, 720));
        background.setFillColor(DARK);
        background.setLineColor(DARK);

        // Accent shape
        XSLFAutoShape accentShape = slide.createAutoShape();
        accentShape.setAnchor(new Rectangle(600, -100, 700, 900));
        accentShape.setFillColor(PRIMARY);
        accentShape.setLineColor(PRIMARY);

        // Thank You text
        XSLFTextShape thankYou = slide.createTextBox();
        thankYou.setAnchor(new Rectangle(100, 200, 800, 150));
        setSingleRun(thankYou, "Thank You!", 72.0, Color.WHITE, true);

        // Subtext
        XSLFTextShape subtext = slide.createTextBox();
        subtext.setAnchor(new Rectangle(100, 380, 800, 100));
        setSingleRun(subtext, "For your attention and engagement\nGenerated by Smart Content Converter", 22.0, new Color(200, 213, 255), false);

        // Footer message
        XSLFTextShape footer = slide.createTextBox();
        footer.setAnchor(new Rectangle(100, 600, 800, 60));
        setSingleRun(footer, "Questions? Discussions?", 18.0, new Color(150, 180, 255), false);
    }

    private static void setSingleRun(XSLFTextShape shape, String text, double size, Color color, boolean bold) {
        shape.clearText();
        XSLFTextParagraph paragraph = shape.addNewTextParagraph();
        paragraph.setTextAlign(TextParagraph.TextAlign.LEFT);
        
        XSLFTextRun run = paragraph.addNewTextRun();
        run.setText(text == null ? "" : text);
        run.setFontFamily("Aptos");
        run.setFontSize(size);
        run.setFontColor(color);
        run.setBold(bold);
    }

    private static String safeName(String preparedBy) {
        return preparedBy == null || preparedBy.trim().isEmpty() ? "Smart Converter User" : preparedBy.trim();
    }
}
