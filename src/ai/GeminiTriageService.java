package ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rates a civic complaint using Google Gemini.
 *
 * The model returns one line: SCORE|PRIORITY|REASON|RESPONDER.
 * If there is no API key, the network fails, or the reply cannot be read,
 * a keyword-based rule set gives the same kind of answer, so the app keeps working.
 */
public class GeminiTriageService {

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";
    private static final String PLACEHOLDER_KEY = "MY_GEMINI_API_KEY";
    private static final String[] PRIORITIES = {"CRITICAL", "HIGH", "MEDIUM", "LOW"};

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private static final Pattern TEXT_FIELD =
            Pattern.compile("\"text\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** The triage answer used by the rest of the app. */
    public static class TriageResult {
        public int urgencyScore;
        public String priorityLevel;
        public String reason;
        public String recommendedResponder;

        public TriageResult(int urgencyScore, String priorityLevel, String reason, String recommendedResponder) {
            this.urgencyScore = urgencyScore;
            this.priorityLevel = priorityLevel;
            this.reason = reason;
            this.recommendedResponder = recommendedResponder;
        }
    }

    /** Asks Gemini to rate the complaint. Never throws; falls back to keyword rules. */
    public static TriageResult analyzeComplaint(String category, String description) {
        String cat = clean(category);
        String desc = clean(description);

        String apiKey = readApiKey();
        if (apiKey != null) {
            TriageResult fromGemini = askGemini(apiKey, cat, desc);
            if (fromGemini != null) {
                return fromGemini;
            }
        }
        return keywordAnalysis(cat, desc);
    }

    // ---------- Gemini call ----------

    private static TriageResult askGemini(String apiKey, String category, String description) {
        String body = "{\"contents\":[{\"parts\":[{\"text\":\""
                + jsonEscape(buildPrompt(category, description))
                + "\"}]}]}";
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(ENDPOINT))
                    .timeout(Duration.ofSeconds(12))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.err.println("[Gemini] HTTP " + response.statusCode() + ", using keyword rules.");
                return null;
            }
            String text = readReplyText(response.body());
            return text == null ? null : parseReply(text);
        } catch (Exception e) {
            System.err.println("[Gemini] Request failed (" + e.getMessage() + "), using keyword rules.");
            return null;
        }
    }

    private static String buildPrompt(String category, String description) {
        return "You are a civic hazard evaluator for Karachi. "
                + "Evaluate the civic problem in category '" + category + "' with description '" + description + "'. "
                + "Reply with ONE line only, in this exact format: SCORE|PRIORITY|REASON|RESPONDER. "
                + "SCORE is an integer from 1 to 10. "
                + "PRIORITY is one of CRITICAL, HIGH, MEDIUM, LOW. "
                + "REASON is one short sentence explaining the risk. "
                + "RESPONDER is the Karachi agency that should handle it.";
    }

    /** Parses SCORE|PRIORITY|REASON|RESPONDER. Returns null if the reply is malformed. */
    static TriageResult parseReply(String text) {
        String[] parts = text.trim().split("\\|");
        if (parts.length < 4) {
            return null;
        }
        String reason = parts[2].trim();
        String responder = parts[3].trim();
        if (reason.isEmpty() || responder.isEmpty()) {
            return null;
        }
        int score = parseScore(parts[0]);
        String priority = normalizePriority(parts[1], score);
        return new TriageResult(score, priority, reason, responder);
    }

    private static int parseScore(String raw) {
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 5;
        }
        int value = Integer.parseInt(digits.length() > 3 ? digits.substring(0, 3) : digits);
        return Math.max(1, Math.min(10, value));
    }

    private static String normalizePriority(String raw, int score) {
        String upper = raw.trim().toUpperCase();
        for (String p : PRIORITIES) {
            if (p.equals(upper)) {
                return p;
            }
        }
        if (score >= 9) return "CRITICAL";
        if (score >= 7) return "HIGH";
        if (score >= 5) return "MEDIUM";
        return "LOW";
    }

    /** Returns the text of the first candidate in a Gemini JSON reply, or null. */
    static String readReplyText(String json) {
        Matcher m = TEXT_FIELD.matcher(json);
        if (!m.find()) {
            return null;
        }
        return jsonUnescape(m.group(1));
    }

    // ---------- Keyword fallback ----------

    private static TriageResult keywordAnalysis(String category, String description) {
        String text = (category + " " + description).toLowerCase();

        if (containsAny(text, "manhole", "electric", "wire", "spark", "danger", "gas")) {
            return new TriageResult(9, "CRITICAL",
                    "High safety hazard posing immediate physical threat to citizens. Urgent dispatch required.",
                    "K-Electric / KMC Emergency Response Team");
        }
        if (containsAny(text, "garbage", "dump", "sewage", "overflow")) {
            return new TriageResult(8, "HIGH",
                    "Significant sanitation and public health hazard affecting neighborhood cleanliness.",
                    "Solid Waste Management Board (SSWMB)");
        }
        if (containsAny(text, "pothole", "crater", "broken road", "road")) {
            return new TriageResult(7, "HIGH",
                    "Major vehicular traffic impediment and accident risk on local roadway.",
                    "Works & Services Department Karachi");
        }
        if (containsAny(text, "water", "leak", "pipe")) {
            return new TriageResult(6, "MEDIUM",
                    "Municipal utility resource loss requiring plumbing repair.",
                    "Karachi Water & Sewerage Board (KWSB)");
        }
        return new TriageResult(5, "MEDIUM",
                "Standard municipal infrastructure maintenance required.",
                "KMC District Municipal Corporation");
    }

    private static boolean containsAny(String text, String... words) {
        for (String w : words) {
            if (text.contains(w)) {
                return true;
            }
        }
        return false;
    }

    // ---------- Helpers ----------

    /** Uses GEMINI_API_KEY from the environment (or a system property). Returns null if not set. */
    private static String readApiKey() {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank()) {
            key = System.getProperty("GEMINI_API_KEY");
        }
        if (key == null || key.isBlank() || key.trim().equals(PLACEHOLDER_KEY)) {
            return null;
        }
        return key.trim();
    }

    private static String clean(String s) {
        return s == null ? "" : s.trim();
    }

    /** Escapes text so it can sit inside a JSON string. Line breaks become spaces. */
    static String jsonEscape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replaceAll("[\\n\\r\\t]", " ");
    }

    /** Reverses JSON escaping for the characters Gemini uses. */
    static String jsonUnescape(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                out.append(next == 'n' || next == 't' || next == 'r' ? ' ' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
