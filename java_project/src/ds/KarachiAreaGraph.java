package ds;

import java.util.*;

public class KarachiAreaGraph {
    public static final String[] KARACHI_AREAS = {
        "Clifton",
        "DHA",
        "Saddar",
        "PECHS",
        "Bahadurabad",
        "Tariq Road",
        "Gulshan-e-Iqbal",
        "Gulzar-e-Hijri (Scheme 33)",
        "North Nazimabad",
        "Nazimabad",
        "FB Area",
        "Lyari",
        "Kemari",
        "SITE",
        "Orangi Town",
        "Korangi",
        "Landhi",
        "Malir"
    };

    private final Map<String, Map<String, Double>> adjList;

    public KarachiAreaGraph() {
        adjList = new HashMap<>();
        initializeKarachiRoads();
    }

    public void addEdge(String u, String v, double weight) {
        adjList.computeIfAbsent(u, k -> new HashMap<>()).put(v, weight);
        adjList.computeIfAbsent(v, k -> new HashMap<>()).put(u, weight);
    }

    private void initializeKarachiRoads() {
        for (String area : KARACHI_AREAS) {
            adjList.putIfAbsent(area, new HashMap<>());
        }

        // Realistic Karachi road network distances in kilometers across all 18 towns
        addEdge("Kemari", "Lyari", 4.2);
        addEdge("Kemari", "Saddar", 6.5);
        addEdge("Kemari", "Clifton", 7.0);

        addEdge("Lyari", "Saddar", 3.8);
        addEdge("Lyari", "SITE", 5.5);

        addEdge("SITE", "Orangi Town", 6.4);
        addEdge("SITE", "Nazimabad", 4.8);
        addEdge("SITE", "Saddar", 7.2);

        addEdge("Orangi Town", "North Nazimabad", 6.0);
        addEdge("Orangi Town", "Nazimabad", 5.5);

        addEdge("North Nazimabad", "Nazimabad", 3.2);
        addEdge("North Nazimabad", "FB Area", 4.5);
        addEdge("North Nazimabad", "Gulzar-e-Hijri (Scheme 33)", 10.5);

        addEdge("Nazimabad", "FB Area", 3.6);
        addEdge("Nazimabad", "Saddar", 6.5);
        addEdge("Nazimabad", "Tariq Road", 6.0);

        addEdge("FB Area", "Gulshan-e-Iqbal", 5.2);
        addEdge("FB Area", "Gulzar-e-Hijri (Scheme 33)", 8.4);

        addEdge("Saddar", "Clifton", 5.2);
        addEdge("Saddar", "PECHS", 4.5);
        addEdge("Saddar", "Tariq Road", 5.4);

        addEdge("Clifton", "DHA", 4.0);

        addEdge("DHA", "PECHS", 7.5);
        addEdge("DHA", "Korangi", 6.2);

        addEdge("PECHS", "Tariq Road", 2.2);
        addEdge("PECHS", "Bahadurabad", 2.5);
        addEdge("PECHS", "Korangi", 8.8);
        addEdge("PECHS", "Malir", 13.5);

        addEdge("Tariq Road", "Bahadurabad", 1.8);
        addEdge("Tariq Road", "Gulshan-e-Iqbal", 5.0);

        addEdge("Bahadurabad", "Gulshan-e-Iqbal", 4.6);

        addEdge("Gulshan-e-Iqbal", "Gulzar-e-Hijri (Scheme 33)", 5.8);
        addEdge("Gulshan-e-Iqbal", "Malir", 11.0);
        addEdge("Gulshan-e-Iqbal", "Korangi", 10.2);

        addEdge("Gulzar-e-Hijri (Scheme 33)", "Malir", 9.5);

        addEdge("Korangi", "Landhi", 5.6);
        addEdge("Korangi", "Malir", 7.2);

        addEdge("Landhi", "Malir", 6.0);
    }

    public static String normalizeAreaName(String area) {
        if (area == null) return "";
        String trimmed = area.trim();
        if (trimmed.equalsIgnoreCase("DHA Phase 5") || trimmed.toLowerCase().startsWith("dha")) {
            return "DHA";
        }
        if (trimmed.equalsIgnoreCase("Gulzar-e-Hijri") || trimmed.toLowerCase().contains("scheme 33")) {
            return "Gulzar-e-Hijri (Scheme 33)";
        }
        for (String canonical : KARACHI_AREAS) {
            if (canonical.equalsIgnoreCase(trimmed)) {
                return canonical;
            }
        }
        return trimmed;
    }

    public List<String> findShortestPath(String start, String target) {
        String s = normalizeAreaName(start);
        String t = normalizeAreaName(target);
        if (!adjList.containsKey(s) || !adjList.containsKey(t)) {
            return Collections.emptyList();
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));

        for (String area : adjList.keySet()) {
            distances.put(area, Double.MAX_VALUE);
        }
        distances.put(s, 0.0);
        pq.add(new NodeDistance(s, 0.0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            String u = current.node;

            if (u.equals(t)) break;
            if (current.distance > distances.get(u)) continue;

            for (Map.Entry<String, Double> neighborEntry : adjList.get(u).entrySet()) {
                String v = neighborEntry.getKey();
                double weight = neighborEntry.getValue();

                double newDist = distances.get(u) + weight;
                if (newDist < distances.get(v)) {
                    distances.put(v, newDist);
                    previous.put(v, u);
                    pq.add(new NodeDistance(v, newDist));
                }
            }
        }

        List<String> path = new ArrayList<>();
        String curr = t;
        if (!previous.containsKey(curr) && !curr.equals(s)) {
            return Collections.emptyList();
        }
        while (curr != null) {
            path.add(0, curr);
            curr = previous.get(curr);
        }
        return path;
    }

    public double getPathDistance(List<String> path) {
        if (path == null || path.size() < 2) return 0.0;
        double total = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            Map<String, Double> edges = adjList.get(path.get(i));
            if (edges != null && edges.containsKey(path.get(i + 1))) {
                total += edges.get(path.get(i + 1));
            }
        }
        return total;
    }

    public Set<String> getAreas() {
        return adjList.keySet();
    }

    private static class NodeDistance {
        String node;
        double distance;

        NodeDistance(String node, double distance) {
            this.node = node;
            this.distance = distance;
        }
    }
}
