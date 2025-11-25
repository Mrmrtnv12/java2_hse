import java.util.*;

class Graph<V> {
    private static final int INITIAL_CAPACITY = 16;
    private static final float LOAD_FACTOR = 0.75f;
    
    private VertexNode<V>[] vertices;
    private int size;
    private final boolean isDirected;
    
    @SuppressWarnings("unchecked")
    public Graph(boolean isDirected) {
        this.vertices = new VertexNode[INITIAL_CAPACITY];
        this.size = 0;
        this.isDirected = isDirected;
    }
    
    public Graph() {
        this(false);
    }
    
    private static class VertexNode<V> {
        V value;
        EdgeNode<V> edges;
        VertexNode<V> next;
        
        VertexNode(V value, VertexNode<V> next) {
            this.value = value;
            this.next = next;
        }
    }
    
    private static class EdgeNode<V> {
        VertexNode<V> target;
        int weight;
        EdgeNode<V> next;
        
        EdgeNode(VertexNode<V> target, int weight, EdgeNode<V> next) {
            this.target = target;
            this.weight = weight;
            this.next = next;
        }
    }
    
    private int hash(V value) {
        return Math.abs(value.hashCode()) % vertices.length;
    }
    
    private VertexNode<V> findVertex(V value) {
        int index = hash(value);
        VertexNode<V> current = vertices[index];
        while (current != null) {
            if (current.value.equals(value)) {
                return current;
            }
            current = current.next;
        }
        return null;
    }
    
    public void addVertex(V v) {
        if (findVertex(v) != null) {
            return;
        }
        int index = hash(v);
        vertices[index] = new VertexNode<>(v, vertices[index]);
        size++;
    }
    
    public void addEdge(V from, V to, int weight) {
        VertexNode<V> fromVertex = findVertex(from);
        VertexNode<V> toVertex = findVertex(to);
        
        if (fromVertex == null || toVertex == null) {
            throw new IllegalArgumentException("Вершины не существуют");
        }
        
        fromVertex.edges = new EdgeNode<>(toVertex, weight, fromVertex.edges);
        
        if (!isDirected) {
            toVertex.edges = new EdgeNode<>(fromVertex, weight, toVertex.edges);
        }
    }
    
    public List<V> getAdjacent(V v) {
        VertexNode<V> vertex = findVertex(v);
        if (vertex == null) {
            return new ArrayList<>();
        }
        
        List<V> adjacent = new ArrayList<>();
        EdgeNode<V> edge = vertex.edges;
        while (edge != null) {
            adjacent.add(edge.target.value);
            edge = edge.next;
        }
        
        return adjacent;
    }
    
    public void dfs(V start) {
        VertexNode<V> startVertex = findVertex(start);
        if (startVertex == null) return;
        
        Set<VertexNode<V>> visited = new HashSet<>();
        Stack<VertexNode<V>> stack = new Stack<>();
        
        stack.push(startVertex);
        
        while (!stack.isEmpty()) {
            VertexNode<V> current = stack.pop();
            
            if (!visited.contains(current)) {
                visited.add(current);
                System.out.print(current.value + " ");
                
                EdgeNode<V> edge = current.edges;
                Stack<VertexNode<V>> tempStack = new Stack<>();
                while (edge != null) {
                    if (!visited.contains(edge.target)) {
                        tempStack.push(edge.target);
                    }
                    edge = edge.next;
                }
                
                while (!tempStack.isEmpty()) {
                    stack.push(tempStack.pop());
                }
            }
        }
        System.out.println();
    }
    
    public void bfs(V start) {
        VertexNode<V> startVertex = findVertex(start);
        if (startVertex == null) return;
        
        Set<VertexNode<V>> visited = new HashSet<>();
        Queue<VertexNode<V>> queue = new LinkedList<>();
        
        queue.offer(startVertex);
        visited.add(startVertex);
        
        while (!queue.isEmpty()) {
            VertexNode<V> current = queue.poll();
            System.out.print(current.value + " ");
            
            EdgeNode<V> edge = current.edges;
            while (edge != null) {
                if (!visited.contains(edge.target)) {
                    visited.add(edge.target);
                    queue.offer(edge.target);
                }
                edge = edge.next;
            }
        }
        System.out.println();
    }
}

public class Main {
    public static void main(String[] args) {
        Graph<String> graph = new Graph<>(false);
        
        graph.addVertex("A");
        graph.addVertex("B");
        graph.addVertex("C");
        graph.addVertex("D");
        
        graph.addEdge("A", "B", 1);
        graph.addEdge("A", "C", 2);
        graph.addEdge("B", "D", 3);
        graph.addEdge("C", "D", 4);
        
        System.out.println("Смежные вершины для A: " + graph.getAdjacent("A"));
        System.out.print("DFS обход из A: ");
        graph.dfs("A");
        System.out.print("BFS обход из A: ");
        graph.bfs("A");
    }
}