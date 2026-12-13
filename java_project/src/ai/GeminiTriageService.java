package ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiTriageService {
    private static final String API_KEY = System.getenv("GEMINI_API_KEY") != null ? System.getenv("GEMINI_API_KEY") : "MY_GEMINI_API_KEY";
    private static final String MODEL_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";

    public static class TriageResult {
        public int urgencyScore;
        public String priorityLevel;
        public String summary;
        public String recommendedResponder;
        public boolean poweredByGemini;

        public TriageResult(int urgencyScore, String priorityLevel, String summary, String recommendedResponder, boolean poweredByGemini) {
            this.urgencyScore = urgencyScore;
            this.priorityLevel = priorityLevel;
            this.summary = summary;
            this.recommendedResponder = recommendedResponder;
            this.poweredByGemini = poweredByGemini;
        }
    }

    public static TriageResult analyzeComplaint(String category, String description) {
        return analyzeComplaint(category, "Karachi", description);
    }

    public static TriageResult analyzeComplaint(String category, String area, String description) {
        String safeArea = (area == null || area.trim().isEmpty()) ? "Karachi" : area.trim();
        String safeCategory = (category == null || category.trim().isEmpty()) ? "Civic Issue" : category.trim();
        String safeDesc = (description == null) ? "" : description.trim();

        // Call Gemini REST API when a valid API key is configured
        if (API_KEY != null && !API_KEY.isEmpty() && !API_KEY.equals("MY_GEMINI_API_KEY")) {
            try {
                String prompt = "You are the FixKarachi AI Civic Hazard Triage Engine. " +
                        "Analyze this civic complaint in Karachi: " +
                        "Area='" + safeArea + "', Category='" + safeCategory + "', Description='" + safeDesc + "'. " +
                        "Evaluate physical danger (open manholes, live electric wires, hospital/school blockages, traffic safety, public health). " +
                        "Return ONLY one single line in this exact pipe-delimited format: " +
                        "SCORE|PRIORITY|REASON|RESPONDER " +
                        "where SCORE is an integer 1 to 10, " +
                        "PRIORITY is strictly one of CRITICAL, HIGH, MEDIUM, LOW, " +
                        "REASON is 1 clear sentence explaining why this priority was assigned, and " +
                        "RESPONDER is the recommended dispatch unit (e.g. 'KMC Sewerage & Emergency Team' or 'Local Welfare Volunteers').";

                String jsonBody = "{\n" +
                        "  \"contents\": [\n" +
                        "    {\n" +
                        "      \"parts\": [\n" +
                        "        { \"text\": \"" + escapeJson(prompt) + "\" }\n" +
                        "      ]\n" +
                        "    }\n" +
                        "  ]\n" +
                        "}";

                HttpClient client = HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(5))
                        .build();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(MODEL_URL + API_KEY))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(10))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    String text = extractTextFromJson(response.body());
                    if (text != null && !text.isEmpty()) {
                        String cleaned = text.replace("`", "").trim();
                        String[] parts = cleaned.split("\\|");
                        if (parts.length >= 4) {
                            int score = Math.max(1, Math.min(10, Integer.parseInt(parts[0].replaceAll("[^0-9]", ""))));
                            String priority = normalizePriority(parts[1], score);
                            String reason = parts[2].trim();
                            String responder = parts[3].trim();
                            return new TriageResult(score, priority, reason, responder, true);
                        } else if (parts.length == 3) {
                            int score = Math.max(1, Math.min(10, Integer.parseInt(parts[0].replaceAll("[^0-9]", ""))));
                            String priority = normalizePriority(parts[1], score);
                            String reason = parts[2].trim();
                            String responder = inferResponder(safeCategory, safeDesc, priority);
                            return new TriageResult(score, priority, reason, responder, true);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("[GeminiTriageService] API call failed: " + e.getMessage() + ". Using smart offline triage engine.");
            }
        }

        return fallbackAnalyzer(safeCategory, safeArea, safeDesc);
    }

    private static TriageResult fallbackAnalyzer(String category, String area, String description) {
        String lower = (category + " " + area + " " + description).toLowerCase();
        int score;
        String priority;
        String reason;

        boolean lifeSafety = lower.contains("manhole") || lower.contains("uncovered") || lower.contains("electric")
                || lower.contains("live wire") || lower.contains("wire") || lower.contains("spark")
                || lower.contains("shock") || lower.contains("gas") || lower.contains("collapse")
                || lower.contains("fire") || lower.contains("fatal");
        boolean criticalZone = lower.contains("hospital") || lower.contains("school") || lower.contains("college")
                || lower.contains("ambulance") || lower.contains("child") || lower.contains("children")
                || lower.contains("highway") || lower.contains("bridge") || lower.contains("emergency");
        boolean highSanitationOrRoad = lower.contains("garbage") || lower.contains("dump") || lower.contains("sewage")
                || lower.contains("sewer") || lower.contains("overflow") || lower.contains("crater")
                || lower.contains("sinkhole") || lower.contains("blocked") || lower.contains("flood");
        boolean mediumUtility = lower.contains("pothole") || lower.contains("broken road") || lower.contains("road")
                || lower.contains("water") || lower.contains("leak") || lower.contains("pipe") || lower.contains("burst");

        if (lifeSafety) {
            score = criticalZone ? 10 : 9;
            priority = "CRITICAL";
            if (lower.contains("electric") || lower.contains("wire") || lower.contains("spark")) {
                reason = "Exposed or sparking electrical hazard in " + area + " creates an immediate electrocution threat to pedestrians and commuters.";
            } else {
                reason = "Uncovered manhole or acute structural hazard in " + area + " poses a severe life-safety risk requiring immediate emergency barricading.";
            }
        } else if (highSanitationOrRoad && criticalZone) {
            score = 9;
            priority = "CRITICAL";
            reason = "Severe obstruction or biohazard near critical public facilities in " + area + " disrupts emergency movement and endangers public health.";
        } else if (highSanitationOrRoad) {
            score = 8;
            priority = "HIGH";
            reason = "Accumulated waste or overflowing sewerage in " + area + " threatens neighborhood sanitation and blocks pedestrian/traffic flow.";
        } else if (mediumUtility) {
            boolean highTrafficArea = lower.contains("saddar") || lower.contains("clifton") || lower.contains("gulshan")
                    || lower.contains("tariq road") || lower.contains("korangi") || lower.contains("shahrah");
            if (lower.contains("pothole") || lower.contains("road")) {
                score = highTrafficArea ? 7 : 6;
                priority = score >= 7 ? "HIGH" : "MEDIUM";
                reason = "Damaged roadway surface in " + area + " increases accident risk and damages passing vehicles.";
            } else {
                score = 6;
                priority = "MEDIUM";
                reason = "Active water line leakage in " + area + " wastes clean municipal water and weakens surrounding road foundations.";
            }
        } else if (lower.contains("light") || lower.contains("dark") || lower.contains("lamp")) {
            score = criticalZone ? 6 : 4;
            priority = criticalZone ? "MEDIUM" : "LOW";
            reason = "Non-functioning street lighting in " + area + " reduces nighttime visibility and requires routine electrical maintenance.";
        } else {
            score = 5;
            priority = "MEDIUM";
            reason = "Reported civic infrastructure issue in " + area + " requires scheduled inspection and municipal repair.";
        }

        String responder = inferResponder(category, description, priority);
        return new TriageResult(score, priority, reason, responder, false);
    }

    private static String inferResponder(String category, String description, String priority) {
        String lower = (category + " " + description).toLowerCase();
        if (lower.contains("manhole") || lower.contains("sewer") || lower.contains("sewage") || lower.contains("drain")) {
            return "KMC Sewerage & Emergency Team";
        }
        if (lower.contains("electric") || lower.contains("wire") || lower.contains("spark") || lower.contains("pole") || lower.contains("light")) {
            return "K-Electric Fault & Streetlight Crew";
        }
        if (lower.contains("garbage") || lower.contains("dump") || lower.contains("waste") || lower.contains("trash")) {
            return "SSWMB Sanitation & Local Welfare Volunteers";
        }
        if (lower.contains("water") || lower.contains("pipe") || lower.contains("leak")) {
            return "Karachi Water & Sewerage Corp (KWSC)";
        }
        if (lower.contains("pothole") || lower.contains("road") || lower.contains("crater")) {
            return "KMC Works & Road Engineering Wing";
        }
        return "CRITICAL".equals(priority) ? "Karachi Emergency Civic Response Unit" : "Local Welfare Volunteers";
    }

    private static String normalizePriority(String raw, int score) {
        if (raw != null) {
            String up = raw.trim().toUpperCase();
            if (up.contains("CRITICAL")) return "CRITICAL";
            if (up.contains("HIGH")) return "HIGH";
            if (up.contains("MEDIUM")) return "MEDIUM";
            if (up.contains("LOW")) return "LOW";
        }
        if (score >= 9) return "CRITICAL";
        if (score >= 7) return "HIGH";
        if (score >= 5) return "MEDIUM";
        return "LOW";
    }

    private static String escapeJson(String str) {
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", " ")
                .replace("\n", " ");
    }

    private static String extractTextFromJson(String json) {
        try {
            int textIdx = json.indexOf("\"text\":");
            if (textIdx != -1) {
                int startQuote = json.indexOf("\"", textIdx + 7);
                if (startQuote == -1) return null;
                StringBuilder sb = new StringBuilder();
                boolean escaped = false;
                for (int i = startQuote + 1; i < json.length(); i++) {
                    char ch = json.charAt(i);
                    if (escaped) {
                        if (ch == 'n' || ch == 'r') sb.append(' ');
                        else sb.append(ch);
                        escaped = false;
                    } else if (ch == '\\') {
                        escaped = true;
                    } else if (ch == '"') {
                        break;
                    } else {
                        sb.append(ch);
                    }
                }
                return sb.toString();
            }
        } catch (Exception ignored) {}
        return null;
    }
}
