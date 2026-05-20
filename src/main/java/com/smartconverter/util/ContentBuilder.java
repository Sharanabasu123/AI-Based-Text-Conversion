package com.smartconverter.util;

import com.smartconverter.model.ProcessedContent;
import com.smartconverter.model.Slide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ContentBuilder {
    private ContentBuilder() {
    }

    public static ProcessedContent buildProcessedContent(String sourceText, String language) {
        ProcessedContent content = new ProcessedContent();
        String cleanSource = normalizeSource(sourceText);
        content.setNotes(cleanSource);
        content.setSlides(buildSlides(cleanSource));
        content.setScript(buildVideoExplanation(cleanSource, language));
        return content;
    }

    public static List<Slide> buildSlides(String sourceText) {
        String cleanSource = normalizeSource(sourceText);
        List<ContentSection> sections = parseSections(cleanSource);
        List<Slide> slides = new ArrayList<>();

        slides.add(new Slide("Introduction", firstBullets(cleanSource, 3)));

        int topicCount = 0;
        for (ContentSection section : sections) {
            if (topicCount >= 8) {
                break;
            }
            List<String> bullets = toBullets(section.body, 5);
            if (!bullets.isEmpty()) {
                slides.add(new Slide(section.title, bullets));
                topicCount++;
            }
        }

        List<String> keyPoints = toBullets(cleanSource, 5);
        if (!keyPoints.isEmpty()) {
            slides.add(new Slide("Key Points", keyPoints));
        }

        List<String> summary = lastBullets(cleanSource, 3);
        if (!summary.isEmpty()) {
            slides.add(new Slide("Summary", summary));
        }

        if (slides.size() < 3) {
            slides.add(new Slide("Main Topics", toBullets(cleanSource, 5)));
            slides.add(new Slide("Conclusion", lastBullets(cleanSource, 3)));
        }

        return slides;
    }

    public static String buildVideoExplanation(String sourceText, String language) {
        String cleanSource = normalizeSource(sourceText);
        if ("kannada".equalsIgnoreCase(language)) {
            return buildKannadaExplanation(cleanSource);
        }
        return buildEnglishExplanation(cleanSource);
    }

    public static String buildPreviewText(String sourceText, String type, String language) {
        String cleanSource = normalizeSource(sourceText);
        if ("ppt".equalsIgnoreCase(type)) {
            StringBuilder builder = new StringBuilder();
            for (Slide slide : buildSlides(cleanSource)) {
                builder.append(slide.getTitle()).append('\n');
                if (slide.getBulletPoints() != null) {
                    for (String point : slide.getBulletPoints()) {
                        builder.append("- ").append(point).append('\n');
                    }
                }
                builder.append('\n');
            }
            return builder.toString().trim();
        }
        if ("script".equalsIgnoreCase(type)) {
            return buildVideoExplanation(cleanSource, language);
        }
        return cleanSource;
    }

    private static String buildEnglishExplanation(String sourceText) {
        List<String> bullets = toBullets(sourceText, 6);
        StringBuilder explanation = new StringBuilder();
        explanation.append("Video Explanation\n\n");
        explanation.append("Introduction\n");
        explanation.append("Hello everyone. In this explanation, we will understand the given topic step by step in a simple student-friendly way.\n\n");
        explanation.append("Explanation\n");
        for (String point : bullets) {
            explanation.append("- ").append(point).append('\n');
            explanation.append("  This means we should look at the idea carefully, connect it with the previous point, and understand why it matters.\n");
        }
        explanation.append("\nExamples\n");
        explanation.append("For example, if this topic appears in class notes or exam preparation, start by identifying the heading, then read each paragraph as one complete idea. After that, note the important terms and connect them with real situations.\n\n");
        explanation.append("Conclusion\n");
        explanation.append("To conclude, the content becomes easier when it is broken into small ideas, revised in order, and explained using simple examples. Read the key points again and use them as a quick study guide.");
        return explanation.toString();
    }

    private static String buildKannadaExplanation(String sourceText) {
        List<String> bullets = toBullets(sourceText, 6);
        StringBuilder explanation = new StringBuilder();
        explanation.append("\u0cb5\u0cc0\u0ca1\u0cbf\u0caf\u0cca \u0cb5\u0cbf\u0cb5\u0cb0\u0ca3\u0cc6\n\n");
        explanation.append("\u0caa\u0cb0\u0cbf\u0c9a\u0caf\n");
        explanation.append("\u0ca8\u0cae\u0cb8\u0ccd\u0c95\u0cbe\u0cb0. \u0c88 \u0cb5\u0cbf\u0cb5\u0cb0\u0ca3\u0cc6\u0caf\u0cb2\u0ccd\u0cb2\u0cbf \u0ca8\u0cc0\u0ca1\u0cbf\u0cb0\u0cc1\u0cb5 \u0cb5\u0cbf\u0cb7\u0caf\u0cb5\u0ca8\u0ccd\u0ca8\u0cc1 \u0cb9\u0c82\u0ca4 \u0cb9\u0c82\u0ca4\u0cb5\u0cbe\u0c97\u0cbf \u0cb8\u0cb0\u0cb3\u0cb5\u0cbe\u0c97\u0cbf \u0c85\u0cb0\u0ccd\u0ca5 \u0cae\u0cbe\u0ca1\u0cbf\u0c95\u0cca\u0cb3\u0ccd\u0cb3\u0cca\u0ca3.\n\n");
        explanation.append("\u0cb5\u0cbf\u0cb5\u0cb0\u0ca3\u0cc6\n");
        for (String point : bullets) {
            explanation.append("- ").append(point).append('\n');
            explanation.append("  \u0c88 \u0c85\u0c82\u0cb6\u0cb5\u0ca8\u0ccd\u0ca8\u0cc1 \u0ca8\u0cbe\u0cb5\u0cc1 \u0cb8\u0cb0\u0cb3 \u0cad\u0cbe\u0cb7\u0cc6\u0caf\u0cb2\u0ccd\u0cb2\u0cbf \u0ca8\u0ccb\u0ca1\u0cbf, \u0c85\u0ca6\u0cb0 \u0caa\u0ccd\u0cb0\u0cae\u0cc1\u0c96\u0ca4\u0cc6\u0caf\u0ca8\u0ccd\u0ca8\u0cc1 \u0c85\u0cb0\u0ccd\u0ca5 \u0cae\u0cbe\u0ca1\u0cbf\u0c95\u0cca\u0cb3\u0ccd\u0cb3\u0cac\u0cc7\u0c95\u0cc1.\n");
        }
        explanation.append("\n\u0c89\u0ca6\u0cbe\u0cb9\u0cb0\u0ca3\u0cc6\u0c97\u0cb3\u0cc1\n");
        explanation.append("\u0c89\u0ca6\u0cbe\u0cb9\u0cb0\u0ca3\u0cc6\u0c97\u0cc6, \u0c88 \u0cb5\u0cbf\u0cb7\u0caf\u0cb5\u0ca8\u0ccd\u0ca8\u0cc1 \u0c93\u0ca6\u0cc1\u0cb5\u0cbe\u0c97 \u0cae\u0cca\u0ca6\u0cb2\u0cc1 \u0cb6\u0cc0\u0cb0\u0ccd\u0cb7\u0cbf\u0c95\u0cc6\u0caf\u0ca8\u0ccd\u0ca8\u0cc1 \u0c97\u0cc1\u0cb0\u0cc1\u0ca4\u0cbf\u0cb8\u0cbf, \u0ca8\u0c82\u0ca4\u0cb0 \u0caa\u0ccd\u0cb0\u0ca4\u0cbf \u0c85\u0c82\u0cb6\u0cb5\u0ca8\u0ccd\u0ca8\u0cc1 \u0c92\u0c82\u0ca6\u0cc1 \u0c86\u0cb2\u0ccb\u0c9a\u0ca8\u0cc6\u0caf\u0cbe\u0c97\u0cbf \u0c85\u0cb0\u0ccd\u0ca5 \u0cae\u0cbe\u0ca1\u0cbf\u0c95\u0cca\u0cb3\u0ccd\u0cb3\u0cbf.\n\n");
        explanation.append("\u0ca8\u0cbf\u0cb7\u0ccd\u0c95\u0cb0\u0ccd\u0cb7\u0cc6\n");
        explanation.append("\u0c95\u0cca\u0ca8\u0cc6\u0caf\u0cb2\u0ccd\u0cb2\u0cbf, \u0c88 \u0cb5\u0cbf\u0cb7\u0caf\u0cb5\u0ca8\u0ccd\u0ca8\u0cc1 \u0c9a\u0cbf\u0c95\u0ccd\u0c95 \u0c9a\u0cbf\u0c95\u0ccd\u0c95 \u0c85\u0c82\u0cb6\u0c97\u0cb3\u0cbe\u0c97\u0cbf \u0cb5\u0cbf\u0cad\u0c9c\u0cbf\u0cb8\u0cbf \u0c93\u0ca6\u0cbf\u0ca6\u0cb0\u0cc6 \u0cb8\u0cc1\u0cb2\u0cad\u0cb5\u0cbe\u0c97\u0cbf \u0ca8\u0cc6\u0ca8\u0caa\u0cbf\u0ca8\u0cb2\u0ccd\u0cb2\u0cbf \u0c87\u0cb0\u0cc1\u0ca4\u0ccd\u0ca4\u0ca6\u0cc6.");
        return explanation.toString();
    }

    private static List<ContentSection> parseSections(String sourceText) {
        List<ContentSection> sections = new ArrayList<>();
        ContentSection current = new ContentSection("Main Topics");

        for (String rawLine : sourceText.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (isHeading(line)) {
                if (!current.body.toString().trim().isEmpty()) {
                    sections.add(current);
                }
                current = new ContentSection(cleanHeading(line));
            } else {
                current.body.append(line).append('\n');
            }
        }

        if (!current.body.toString().trim().isEmpty()) {
            sections.add(current);
        }
        return sections;
    }

    private static List<String> firstBullets(String sourceText, int limit) {
        List<String> bullets = toBullets(sourceText, limit);
        return bullets.isEmpty() ? Arrays.asList("Study the provided content in a structured order.") : bullets;
    }

    private static List<String> lastBullets(String sourceText, int limit) {
        List<String> allBullets = toBullets(sourceText, 50);
        if (allBullets.size() <= limit) {
            return allBullets;
        }
        return new ArrayList<>(allBullets.subList(allBullets.size() - limit, allBullets.size()));
    }

    private static List<String> toBullets(CharSequence text, int limit) {
        List<String> bullets = new ArrayList<>();
        String source = text == null ? "" : text.toString();

        for (String rawLine : source.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || isHeading(line)) {
                continue;
            }
            if (isBullet(line)) {
                bullets.add(cleanBullet(line));
            } else {
                for (String sentence : line.split("(?<=[.!?])\\s+")) {
                    String clean = sentence.trim();
                    if (!clean.isEmpty()) {
                        bullets.add(clean);
                    }
                    if (bullets.size() >= limit) {
                        return trimBullets(bullets);
                    }
                }
            }
            if (bullets.size() >= limit) {
                return trimBullets(bullets);
            }
        }

        return trimBullets(bullets);
    }

    private static List<String> trimBullets(List<String> bullets) {
        List<String> trimmed = new ArrayList<>();
        for (String bullet : bullets) {
            String clean = bullet.replaceAll("\\s+", " ").trim();
            if (clean.length() > 165) {
                clean = clean.substring(0, 162).trim() + "...";
            }
            if (!clean.isEmpty()) {
                trimmed.add(clean);
            }
        }
        return trimmed;
    }

    private static boolean isHeading(String line) {
        if (line.matches("^#{1,6}\\s+.+")) {
            return true;
        }
        if (line.endsWith(":") && line.length() <= 90) {
            return true;
        }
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

    private static String normalizeSource(String sourceText) {
        if (sourceText == null || sourceText.trim().isEmpty()) {
            return "Untitled study material";
        }
        return sourceText.replace("\r\n", "\n").replace('\r', '\n').trim();
    }

    private static final class ContentSection {
        private final String title;
        private final StringBuilder body = new StringBuilder();

        private ContentSection(String title) {
            this.title = title == null || title.trim().isEmpty() ? "Main Topics" : title.trim();
        }
    }
}
