package ds;

import java.util.*;

public class KarachiAreaGraph {
    private Map<String, Map<String, Double>> adjList;

    public KarachiAreaGraph() {
        adjList = new HashMap<>();
        initializeKarachiRoads();
    }

    public void addEdge(String u, String v, double weight) {
        adjList.computeIfAbsent(u, k -> new HashMap<>()).put(v, weight);
        adjList.computeIfAbsent(v, k -> new HashMap<>()).put(u, weight);
    }

    private void initializeKarachiRoads() {
        String[] areas = {
            "Clifton", "DHA", "Saddar", "PECHS", "Bahadurabad", "Tariq Road",
            "Gulshan-e-Iqbal", "Gulzar-e-Hijri (Scheme 33)", "North Nazimabad",
            "Nazimabad", "FB Area", "Lyari", "Kemari", "SITE", "Orangi Town",
            "Korangi", "Landhi", "Malir"
        };
        for (String area : areas) {
            adjList.putIfAbsent(area, new HashMap<>());
        }

        // Add realistic Karachi road network distances in km between 18 towns
        addEdge("Saddar", "PECHS", 4.5);
        addEdge("Saddar", "Clifton", 5.2);
        addEdge("Saddar", "Lyari", 3.8);
        addEdge("Saddar", "Kemari", 6.0);
        addEdge("PECHS", "Bahadurabad", 2.1);
        addEdge("PECHS", "Tariq Road", 1.8);
        addEdge("PECHS", "DHA", 7.5);
        addEdge("Clifton", "DHA", 4.0);
        addEdge("Bahadurabad", "Tariq Road", 1.5);
        addEdge("Bahadurabad", "Gulshan-e-Iqbal", 5.0);
        addEdge("Gulshan-e-Iqbal", "Gulzar-e-Hijri (Scheme 33)", 4.2);
        addEdge("Gulshan-e-Iqbal", "North Nazimabad", 8.5);
        addEdge("Gulshan-e-Iqbal", "FB Area", 3.5);
        addEdge("North Nazimabad", "Nazimabad", 2.5);
        addEdge("Nazimabad", "FB Area", 3.0);
        addEdge("Nazimabad", "SITE", 4.0);
        addEdge("SITE", "Orangi Town", 5.0);
        addEdge("Orangi Town", "North Nazimabad", 6.5);
        addEdge("PECHS", "Korangi", 9.0);
        addEdge("Korangi", "Landhi", 4.5);
        addEdge("Landhi", "Malir", 7.0);
        addEdge("Gulzar-e-Hijri (Scheme 33)", "Malir", 8.0);
    }

    public List<String> findShortestPath(String start, String target) {
        if (!adjList.containsKey(start) || !adjList.containsKey(target)) {
            return Collections.emptyList();
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));

        for (String area : adjList.keySet()) {
            distances.put(area, Double.MAX_VALUE);
        }
        distances.put(start, 0.0);
        pq.add(new NodeDistance(start, 0.0));

        while (!pq.isEmpty()) {
            NodeDistance current = pq.poll();
            String u = current.node;

            if (u.equals(target)) break;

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
        String curr = target;
        if (!previous.containsKey(curr) && !curr.equals(start)) {
            return Collections.emptyList();
        }
        while (curr != null) {
            path.add(0, curr);
            curr = previous.get(curr);
        }
        return path;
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
