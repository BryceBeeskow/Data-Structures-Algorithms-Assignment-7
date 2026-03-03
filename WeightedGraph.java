import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;


/*
 * Bryce Beeskow
 * CSC 420 Data Structures & Algorithms
 * Session 7 Assignment Weighted Graphs
 * 3/4/2026
 */

public class WeightedGraph {

    // Adjacency list: each city maps to a list of edges
    private Map<String, List<Edge>> adjList;

    
   //Constructor Initializes the adjacency list.
    public WeightedGraph() {
        adjList = new HashMap<>();
    }

    //Adds a city (vertex) to the graph.
    public void addVertex(String city) {
        adjList.putIfAbsent(city, new ArrayList<>());
    }
    
    //Adds a weighted edge to the graph.
    public void addEdge(String source, String destination, double weight) {
        addVertex(source);
        addVertex(destination);
        adjList.get(source).add(new Edge(destination, weight));
    }

    //Returns all vertices in the graph.
    public Set<String> getVertices() {
        return adjList.keySet();
    }

    /**
     * Dijkstra’s Algorithm
     * Finds the shortest path between two cities.
     * @param start Starting city
     * @param end Destination city
     * @param path List that stores the final path
     * @return Total cost of shortest path
     */
    public double dijkstra(String start, String end, List<String> path) {

        Map<String, Double> distance = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Node> pq = new PriorityQueue<>();

        // Initialize all distances to infinity
        for (String city : adjList.keySet()) {
            distance.put(city, Double.MAX_VALUE);
        }

        distance.put(start, 0.0);
        pq.add(new Node(start, 0));

        while (!pq.isEmpty()) {
            Node current = pq.poll();

            for (Edge edge : adjList.get(current.city)) {
                double newDist = distance.get(current.city) + edge.weight;

                if (newDist < distance.get(edge.destination)) {
                    distance.put(edge.destination, newDist);
                    previous.put(edge.destination, current.city);
                    pq.add(new Node(edge.destination, newDist));
                }
            }
        }

        // Build path from end back to start
        String step = end;
        while (step != null) {
            path.add(0, step);
            step = previous.get(step);
        }

        return distance.get(end);
    }

    /**
     * Prim’s Algorithm
     * Generates a Minimum Spanning Tree starting from a city.
     */
    public void primMST(String start) {

        Set<String> visited = new HashSet<>();
        PriorityQueue<MSTEdge> pq = new PriorityQueue<>();

        visited.add(start);

        for (Edge edge : adjList.get(start)) {
            pq.add(new MSTEdge(start, edge.destination, edge.weight));
        }

        System.out.println("\nMinimum Spanning Tree:");

        while (!pq.isEmpty()) {
            MSTEdge edge = pq.poll();

            if (!visited.contains(edge.destination)) {
                visited.add(edge.destination);

                System.out.println(edge.source + " - " +
                        edge.destination + " : " + edge.weight);

                for (Edge next : adjList.get(edge.destination)) {
                    if (!visited.contains(next.destination)) {
                        pq.add(new MSTEdge(edge.destination,
                                next.destination,
                                next.weight));
                    }
                }
            }
        }
    }

    
    //Inner class representing an edge.
    private class Edge {
        String destination;
        double weight;

        Edge(String destination, double weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }
    
    //Helper class used for Dijkstra priority queue.
    private class Node implements Comparable<Node> {
        String city;
        double distance;

        Node(String city, double distance) {
            this.city = city;
            this.distance = distance;
        }

        public int compareTo(Node other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    
    //Helper class used for Prim’s algorithm.
    private class MSTEdge implements Comparable<MSTEdge> {
        String source;
        String destination;
        double weight;

        MSTEdge(String source, String destination, double weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }

        public int compareTo(MSTEdge other) {
            return Double.compare(this.weight, other.weight);
        }
    }
    public static void main(String[] args) throws IOException {

        System.out.println("Submitted by Bryce Beeskow - beeskowb@csp.edu");
        System.out.println("I certify that this is my own work\n");

        WeightedGraph graph = new WeightedGraph();

        // Read the file and build the graph
        BufferedReader br = new BufferedReader(new FileReader("cities.txt"));
        String line;

        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            graph.addEdge(parts[0], parts[1],
                    Double.parseDouble(parts[2]));
        }

        br.close();

        // Ordered city list to match assignment numbering
        List<String> cities = Arrays.asList(
                "Hollywood",
                "San Francisco",
                "Salt Lake City",
                "Albuquerque",
                "Seattle",
                "Calgary",
                "Helena",
                "Winnipeg",
                "Denver",
                "Dallas",
                "Duluth",
                "Kansas City",
                "Chicago",
                "Montreal",
                "Atlanta",
                "New Orleans",
                "New York",
                "Washington",
                "Miami"
        );

        // Display menu
        System.out.println("\nPlease select a Starting and Destination city:");
        for (int i = 0; i < cities.size(); i++) {
            System.out.println(i + " > " + cities.get(i));
        }

        Scanner scanner = new Scanner(System.in);
        int startIndex;
        int endIndex;

        // Input validation for starting city
        while (true) {
            System.out.println("Please enter starting city:");
            if (scanner.hasNextInt()) {
                startIndex = scanner.nextInt();
                if (startIndex >= 0 && startIndex < cities.size())
                    break;
            } else {
                scanner.next();
            }
            System.out.println("Invalid selection. Try again.");
        }

        // Input validation for destination city
        while (true) {
            System.out.println("Please enter destination city:");
            if (scanner.hasNextInt()) {
                endIndex = scanner.nextInt();
                if (endIndex >= 0 && endIndex < cities.size())
                    break;
            } else {
                scanner.next();
            }
            System.out.println("Invalid selection. Try again.");
        }

        String startCity = cities.get(startIndex);
        String endCity = cities.get(endIndex);

        // Generate MST
        graph.primMST(startCity);

        // Find shortest path
        List<String> path = new ArrayList<>();
        double cost = graph.dijkstra(startCity, endCity, path);

        System.out.println("\nThe shortest route from " +
                startCity + " to " + endCity + ":");

        for (int i = 0; i < path.size(); i++) {
            if (i != path.size() - 1)
                System.out.print(path.get(i) + " >> ");
            else
                System.out.print(path.get(i));
        }

        System.out.println(" (cost " + cost + ")");
    }
}
