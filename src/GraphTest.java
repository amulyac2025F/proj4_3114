import student.TestCase;

/**
 * Tests for the Graph class.
 *
 * @author {Your Name Here}
 * @version {Put Something Here}
 */
public class GraphTest extends TestCase {
    /** Graph under test, starting with 2 node spots */
    private Graph graph;

    /**
     * Create a new graph before each test.
     */
    public void setUp() {
        graph = new Graph(2);
    }


    /**
     * Check what print() outputs.
     *
     * @param components
     *            Expected number of connected components
     * @param largest
     *            Expected size of the largest component
     */
    private void assertPrint(int components, int largest) {
        systemOut().clearHistory();
        graph.print();
        assertFuzzyEquals("There are " + components + " connected components\n"
            + "The largest connected component has " + largest + " elements\n",
            systemOut().getHistory());
    }


    /**
     * New nodes are numbered in order, and the arrays double when
     * they run out of room.
     */
    public void testNewNodeAndGrow() {
        assertEquals(0, graph.newNode());
        assertEquals(1, graph.newNode());
        assertEquals(2, graph.newNode());
        assertEquals(3, graph.newNode());
        assertEquals(4, graph.newNode());
        // the new spots can hold edges after growing
        graph.addEdge(0, 4);
        assertTrue(graph.hasEdge(4, 0));
    }


    /**
     * An empty graph has no components.
     */
    public void testPrintEmpty() {
        assertPrint(0, 0);
    }


    /**
     * Nodes with no edges are each their own component.
     */
    public void testPrintNoEdges() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        assertPrint(3, 1);
    }


    /**
     * addEdge links both directions, and hasEdge finds an edge
     * anywhere in a list.
     */
    public void testAddAndHasEdge() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        assertFalse(graph.hasEdge(0, 1));
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        assertTrue(graph.hasEdge(0, 1));
        assertTrue(graph.hasEdge(1, 0));
        assertTrue(graph.hasEdge(0, 2));
        assertTrue(graph.hasEdge(2, 0));
        assertFalse(graph.hasEdge(1, 2));
    }


    /**
     * Union/find joins chains into one component and keeps separate
     * groups apart.
     */
    public void testPrintComponents() {
        for (int i = 0; i < 7; i++) {
            graph.newNode();
        }
        graph.addEdge(0, 1);
        graph.addEdge(2, 3);
        graph.addEdge(3, 4);
        graph.addEdge(4, 1);
        graph.addEdge(5, 6);
        assertPrint(2, 5);
    }


    /**
     * Removing a node that is first in its neighbor's list.
     */
    public void testRemoveFirstInList() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        // node 1's list holds only 0, so 0 is first there
        graph.removeNode(0);
        assertFalse(graph.hasEdge(1, 0));
        assertFalse(graph.hasEdge(2, 0));
        assertPrint(2, 1);
    }


    /**
     * Removing a node that is in the middle or end of a neighbor's
     * list.
     */
    public void testRemoveLaterInList() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        graph.newNode();
        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(0, 3);
        // node 0's list is 3, 2, 1, so 1 is last and 2 is in the middle
        graph.removeNode(1);
        assertFalse(graph.hasEdge(0, 1));
        assertTrue(graph.hasEdge(0, 2));
        assertTrue(graph.hasEdge(0, 3));
        graph.removeNode(2);
        assertFalse(graph.hasEdge(0, 2));
        assertTrue(graph.hasEdge(0, 3));
        assertPrint(1, 2);
    }


    /**
     * Removing a node can split a component in two.
     */
    public void testRemoveSplitsComponent() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        assertPrint(1, 3);
        graph.removeNode(1);
        assertPrint(2, 1);
    }


    /**
     * A removed node's number is reused by the next new node, and the
     * reused node starts with no edges.
     */
    public void testReuseRemovedNode() {
        graph.newNode();
        graph.newNode();
        graph.newNode();
        graph.addEdge(1, 2);
        graph.removeNode(1);
        assertEquals(1, graph.newNode());
        assertFalse(graph.hasEdge(1, 2));
        assertEquals(3, graph.newNode());
        assertPrint(4, 1);
    }
}
