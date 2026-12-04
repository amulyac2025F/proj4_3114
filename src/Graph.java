/**
 * Undirected graph stored as an adjacency list.
 *
 * @author {Your Name Here}
 * @version {Put Something Here}
 */
public class Graph {
    /** Marks a root in the union/find parent array */
    private static final int ROOT = -1;

    /** Head of the edge list for each node */
    private Edge[] adj;
    /** Whether each node number is currently in use */
    private boolean[] inUse;
    /** Number of node spots used so far (including removed ones) */
    private int numNodes;

    /**
     * Create an empty graph.
     *
     * @param size
     *            Starting number of node spots
     */
    public Graph(int size) {
        adj = new Edge[size];
        inUse = new boolean[size];
        numNodes = 0;
    }


    /**
     * Add a new node, reusing a removed spot if there is one,
     * and doubling the arrays if they are full.
     *
     * @return the new node's number
     */
    public int newNode() {
        for (int i = 0; i < numNodes; i++) {
            if (!inUse[i]) {
                inUse[i] = true;
                return i;
            }
        }
        if (numNodes == adj.length) {
            // larger edge list array
            Edge[] newAdj = new Edge[adj.length * 2];
            // larger in-use array
            boolean[] newInUse = new boolean[adj.length * 2];
            for (int i = 0; i < adj.length; i++) {
                newAdj[i] = adj[i];
                newInUse[i] = inUse[i];
            }
            adj = newAdj;
            inUse = newInUse;
        }
        inUse[numNodes] = true;
        numNodes++;
        return numNodes - 1;
    }


    /**
     * Check whether two nodes are connected by an edge.
     *
     * @param a
     *            First node
     * @param b
     *            Second node
     * @return true if the edge exists
     */
    public boolean hasEdge(int a, int b) {
        for (Edge e = adj[a]; e != null; e = e.next) {
            if (e.to == b) {
                return true;
            }
        }
        return false;
    }


    /**
     * Add an undirected edge between two nodes.
     *
     * @param a
     *            First node
     * @param b
     *            Second node
     */
    public void addEdge(int a, int b) {
        adj[a] = new Edge(b, adj[a]);
        adj[b] = new Edge(a, adj[b]);
    }


    /**
     * Remove a node and every edge touching it.
     *
     * @param node
     *            Node to remove
     */
    public void removeNode(int node) {
        for (Edge e = adj[node]; e != null; e = e.next) {
            // neighbor whose list still points back to node
            int other = e.to;
            if (adj[other].to == node) {
                adj[other] = adj[other].next;
            }
            else {
                // edge just before the one pointing to node
                Edge prev = adj[other];
                while (prev.next.to != node) {
                    prev = prev.next;
                }
                prev.next = prev.next.next;
            }
        }
        adj[node] = null;
        inUse[node] = false;
    }


    /**
     * Use union/find to print the number of connected components
     * and the size of the largest one.
     */
    public void print() {
        // parent of each node in the union/find forest
        int[] parent = new int[numNodes];
        for (int i = 0; i < numNodes; i++) {
            parent[i] = ROOT;
        }
        for (int v = 0; v < numNodes; v++) {
            for (Edge e = adj[v]; e != null; e = e.next) {
                // roots of the two ends of the edge
                int rootV = find(parent, v);
                int rootW = find(parent, e.to);
                if (rootV != rootW) {
                    parent[rootV] = rootW;
                }
            }
        }

        // number of nodes under each root
        int[] treeSize = new int[numNodes];
        // number of connected components
        int components = 0;
        // size of the largest component
        int largest = 0;
        for (int v = 0; v < numNodes; v++) {
            if (inUse[v]) {
                // root of v's component
                int root = find(parent, v);
                if (root == v) {
                    components++;
                }
                treeSize[root]++;
                largest = Math.max(largest, treeSize[root]);
            }
        }
        System.out.println("There are " + components + " connected components");
        System.out.println("The largest connected component has " + largest
            + " elements");
    }


    /**
     * Find the root of a node's tree, compressing the path on the way.
     *
     * @param parent
     *            Parent array
     * @param node
     *            Node to start from
     * @return the root
     */
    private int find(int[] parent, int node) {
        if (parent[node] == ROOT) {
            return node;
        }
        parent[node] = find(parent, parent[node]);
        return parent[node];
    }

    /**
     * One entry in a node's edge list.
     */
    private static class Edge {
        /** Node at the other end of this edge */
        private int to;
        /** Next edge in the list */
        private Edge next;

        /**
         * @param to
         *            Node at the other end
         * @param next
         *            Next edge in the list
         */
        Edge(int to, Edge next) {
            this.to = to;
            this.next = next;
        }
    }
}
