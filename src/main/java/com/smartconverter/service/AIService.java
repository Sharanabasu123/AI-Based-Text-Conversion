package com.smartconverter.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.smartconverter.model.ProcessedContent;
import com.smartconverter.model.Slide;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AIService {
    private static final String API_URL_ENV = "SMARTCONVERTER_API_URL";
    private static final String API_KEY_ENV = "SMARTCONVERTER_API_KEY";
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 20000;

    private final Gson gson = new Gson();

    public ProcessedContent processText(String inputText) {
        String apiUrl = System.getenv(API_URL_ENV);
        if (apiUrl != null && !apiUrl.trim().isEmpty()) {
            try {
                ProcessedContent apiContent = callRemoteAiApi(apiUrl.trim(), inputText);
                if (apiContent != null) {
                    return apiContent;
                }
            } catch (IOException e) {
                System.err.println("Remote AI API call failed: " + e.getMessage());
            }
        }

        return mockProcessText(inputText);
    }

    private ProcessedContent callRemoteAiApi(String apiUrl, String inputText) throws IOException {
        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestProperty("Content-Type", "application/json");

        String apiKey = System.getenv(API_KEY_ENV);
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            connection.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
        }

        connection.setDoOutput(true);

        JsonObject requestJson = new JsonObject();
        requestJson.addProperty("text", inputText);
        requestJson.addProperty("requestType", "content_conversion");

        try (DataOutputStream out = new DataOutputStream(connection.getOutputStream())) {
            out.writeBytes(requestJson.toString());
            out.flush();
        }

        int status = connection.getResponseCode();
        InputStream responseStream = status >= 200 && status < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        String responseBody = readStream(responseStream);
        if (status < 200 || status >= 300) {
            throw new IOException("AI API returned HTTP " + status + ": " + responseBody);
        }

        JsonObject responseJson = JsonParser.parseString(responseBody).getAsJsonObject();
        return parseProcessedContent(responseJson);
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }

        StringBuilder textBuilder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                textBuilder.append(line);
            }
        }
        return textBuilder.toString();
    }

    private ProcessedContent parseProcessedContent(JsonObject json) {
        ProcessedContent content = new ProcessedContent();
        content.setNotes(getString(json, "notes", null));
        content.setScript(getString(json, "script", null));

        List<Slide> slides = new ArrayList<>();
        JsonArray slidesArray = json.has("slides") && json.get("slides").isJsonArray()
                ? json.getAsJsonArray("slides")
                : null;

        if (slidesArray != null) {
            for (JsonElement slideElement : slidesArray) {
                if (!slideElement.isJsonObject()) {
                    continue;
                }
                JsonObject slideObject = slideElement.getAsJsonObject();
                String title = getString(slideObject, "title", "");
                List<String> bulletPoints = new ArrayList<>();
                if (slideObject.has("bulletPoints") && slideObject.get("bulletPoints").isJsonArray()) {
                    for (JsonElement pointElement : slideObject.getAsJsonArray("bulletPoints")) {
                        bulletPoints.add(pointElement.getAsString());
                    }
                }
                slides.add(new Slide(title, bulletPoints));
            }
        }

        if (content.getNotes() == null || content.getNotes().trim().isEmpty()) {
            content.setNotes("No notes returned from API.");
        }
        if (content.getScript() == null || content.getScript().trim().isEmpty()) {
            content.setScript("No script returned from API.");
        }
        if (slides.isEmpty()) {
            slides = createDefaultSlides();
        }

        content.setSlides(slides);
        return content;
    }

    private String getString(JsonObject json, String name, String defaultValue) {
        return json.has(name) && json.get(name).isJsonPrimitive()
                ? json.get(name).getAsString()
                : defaultValue;
    }

    private ProcessedContent mockProcessText(String inputText) {
        ProcessedContent content = new ProcessedContent();

        String notes = "Here are the simple summarized notes based on your input:\n\n" +
                "- The provided text contains multiple key concepts.\n" +
                "- We extracted the main ideas to make it easy to understand.\n" +
                "- This is a highly simplified version suitable for quick reading and exam preparation.\n" +
                "- The core message is preserved while removing complex vocabulary.";
        content.setNotes(notes);

        String script = "Hello everyone, welcome to this presentation.\n\n" +
                "Today we will be discussing the topic you provided.\n" +
                "First, let's look at the main concepts. The text talks about some fundamental ideas that are easy to grasp once broken down.\n" +
                "Next, we see that summarizing information helps in retaining knowledge better.\n" +
                "Thank you for watching, and I hope this explanation makes the topic clear!";
        content.setScript(script);

        List<Slide> slides = createDefaultSlides();
        content.setSlides(slides);

        return content;
    }

    private List<Slide> createDefaultSlides() {
        List<Slide> slides = new ArrayList<>();
        slides.add(new Slide("Introduction to the Topic", Arrays.asList("Welcome to the presentation", "Overview of the main concepts", "Why this matters")));
        slides.add(new Slide("Key Concept 1", Arrays.asList("First major point from the text", "Supporting detail A", "Supporting detail B")));
        slides.add(new Slide("Key Concept 2", Arrays.asList("Second major point", "How it connects to the first point", "Examples and applications")));
        slides.add(new Slide("Summary and Conclusion", Arrays.asList("Recap of the main ideas", "Final thoughts", "Q&A session")));
        return slides;
    }
}
