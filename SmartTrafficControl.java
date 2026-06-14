import java.util.*;

public class SmartTrafficControl {

    static class Vehicle implements Comparable<Vehicle> {
        String id;
        String type;
        int priority;
        String source;
        String destination;

        Vehicle(String id, String type, String source, String destination) {
            this.id = id;
            this.type = type;
            this.source = source;
            this.destination = destination;
            this.priority = type.equals("emergency") ? 1 : 2;
        }

        @Override
        public int compareTo(Vehicle other) {
            return this.priority - other.priority;
        }

        @Override
        public String toString() {
            return "[" + type.toUpperCase() + "] Vehicle " + id +
                    " (" + source + " → " + destination + ")";
        }
    }

    static class Graph {
        Map<String, List<int[]>> adjList = new HashMap<>();
        Map<String, Integer> nodeIndex = new HashMap<>();
        List<String> nodes = new ArrayList<>();

        void addIntersection(String name) {
            if (!nodeIndex.containsKey(name)) {
                nodeIndex.put(name, nodes.size());
                nodes.add(name);
                adjList.put(name, new ArrayList<>());
            }
        }

        void addRoad(String from, String to, int weight) {
            addIntersection(from);
            addIntersection(to);
            int toIndex = nodeIndex.get(to);
            int fromIndex = nodeIndex.get(from);
            adjList.get(from).add(new int[]{toIndex, weight});
            adjList.get(to).add(new int[]{fromIndex, weight});
        }

        List<String> shortestPath(String src, String dest) {
            int n = nodes.size();
            int[] dist = new int[n];
            int[] prev = new int[n];
            Arrays.fill(dist, Integer.MAX_VALUE);
            Arrays.fill(prev, -1);

            int srcIdx = nodeIndex.get(src);
            int destIdx = nodeIndex.get(dest);
            dist[srcIdx] = 0;

            PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
            pq.offer(new int[]{0, srcIdx});

            while (!pq.isEmpty()) {
                int[] curr = pq.poll();
                int currDist = curr[0];
                int currNode = curr[1];

                if (currDist > dist[currNode]) continue;

                String nodeName = nodes.get(currNode);
                for (int[] edge : adjList.get(nodeName)) {
                    int neighbor = edge[0];
                    int weight = edge[1];
                    int newDist = dist[currNode] + weight;

                    if (newDist < dist[neighbor]) {
                        dist[neighbor] = newDist;
                        prev[neighbor] = currNode;
                        pq.offer(new int[]{newDist, neighbor});
                    }
                }
            }

            List<String> path = new ArrayList<>();
            for (int at = destIdx; at != -1; at = prev[at]) {
                path.add(nodes.get(at));
            }
            Collections.reverse(path);

            if (path.isEmpty() || !path.get(0).equals(src)) {
                return Collections.emptyList();
            }

            System.out.println("  Shortest Distance: " + dist[destIdx] + " units");
            return path;
        }
    }

    static class TrafficController {
        Queue<Vehicle> vehicleQueue = new LinkedList<>();
        PriorityQueue<Vehicle> priorityQueue = new PriorityQueue<>();
        HashMap<String, String> signalMap = new HashMap<>();
        Stack<String> historyStack = new Stack<>();
        LinkedList<String> fullLog = new LinkedList<>();
        Graph graph = new Graph();

        void setupNetwork() {
            graph.addRoad("A", "B", 4);
            graph.addRoad("A", "C", 2);
            graph.addRoad("B", "D", 5);
            graph.addRoad("C", "D", 8);
            graph.addRoad("C", "E", 10);
            graph.addRoad("D", "E", 2);
            graph.addRoad("D", "F", 6);
            graph.addRoad("E", "F", 3);

            signalMap.put("A", "GREEN");
            signalMap.put("B", "RED");
            signalMap.put("C", "GREEN");
            signalMap.put("D", "GREEN");
            signalMap.put("E", "RED");
            signalMap.put("F", "GREEN");

            System.out.println("Road network set up with intersections: A, B, C, D, E, F");
        }

        void addVehicle(Vehicle v) {
            if (v.type.equals("emergency")) {
                priorityQueue.offer(v);
                System.out.println("Emergency vehicle added: " + v);
            } else {
                vehicleQueue.offer(v);
                System.out.println("Normal vehicle added: " + v);
            }
        }

        void processVehicles() {
            System.out.println("\n--- Processing Emergency Vehicles First ---");
            while (!priorityQueue.isEmpty()) {
                processOne(priorityQueue.poll());
            }

            System.out.println("\n--- Processing Normal Vehicles ---");
            while (!vehicleQueue.isEmpty()) {
                processOne(vehicleQueue.poll());
            }
        }

        void processOne(Vehicle v) {
            System.out.println("\nProcessing: " + v);

            String signal = signalMap.getOrDefault(v.source, "GREEN");
            System.out.println("  Signal at " + v.source + ": " + signal);

            if (signal.equals("RED") && !v.type.equals("emergency")) {
                System.out.println("  Vehicle held at RED signal.");
                String logEntry = v + " -> HELD at " + v.source;
                historyStack.push(logEntry);
                fullLog.add(logEntry);
                return;
            }

            List<String> path = graph.shortestPath(v.source, v.destination);
            if (path.isEmpty()) {
                System.out.println("  No route found!");
            } else {
                System.out.println("  Route: " + String.join(" -> ", path));
            }

            String logEntry = v + " -> Route: " + String.join("->", path);
            historyStack.push(logEntry);
            fullLog.add(logEntry);
        }

        void showRecentHistory() {
            System.out.println("\n========== RECENT HISTORY (Stack) ==========");
            Stack<String> temp = (Stack<String>) historyStack.clone();
            int count = 1;
            while (!temp.isEmpty()) {
                System.out.println(count++ + ". " + temp.pop());
            }
        }

        void showFullLog() {
            System.out.println("\n========== FULL TRAFFIC LOG (LinkedList) ==========");
            int count = 1;
            for (String entry : fullLog) {
                System.out.println(count++ + ". " + entry);
            }
        }

        void showSignals() {
            System.out.println("\n========== INTERSECTION SIGNALS (HashMap) ==========");
            for (Map.Entry<String, String> entry : signalMap.entrySet()) {
                System.out.println("  Intersection " + entry.getKey() + " -> " + entry.getValue());
            }
        }
    }

    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("  SMART TRAFFIC CONTROL & ROUTE OPTIMIZER  ");
        System.out.println("  University of Punjab - DSA Project        ");
        System.out.println("============================================\n");

        TrafficController controller = new TrafficController();

        controller.setupNetwork();
        controller.showSignals();

        System.out.println("\n========== ADDING VEHICLES ==========");
        controller.addVehicle(new Vehicle("V001", "normal",    "A", "F"));
        controller.addVehicle(new Vehicle("V002", "emergency", "B", "F"));
        controller.addVehicle(new Vehicle("V003", "normal",    "C", "E"));
        controller.addVehicle(new Vehicle("V004", "emergency", "A", "D"));
        controller.addVehicle(new Vehicle("V005", "normal",    "B", "E"));

        System.out.println("\n========== PROCESSING VEHICLES ==========");
        controller.processVehicles();

        controller.showRecentHistory();
        controller.showFullLog();

        System.out.println("\nSimulation Complete!");
    }
}

