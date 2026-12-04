import student.TestCase;

/**
 * @author <Put something here>
 * @version <Put something here>
 */
public class HashTest extends TestCase {
    /** Table under test, starting with 10 slots */
    private Hash table;

    /**
     * Sets up the tests that follow. In general, used for initialization
     */
    public void setUp() {
        table = new Hash(10);
    }


    /**
     * Check out the sfold method
     *
     * @throws Exception
     *             either a IOException or FileNotFoundException
     */
    public void testSfold() throws Exception {
        assertTrue(Hash.h("a", 10000) == 97);
        assertTrue(Hash.h("b", 10000) == 98);
        assertTrue(Hash.h("aaaa", 10000) == 1873);
        assertTrue(Hash.h("aaab", 10000) == 9089);
        assertTrue(Hash.h("baaa", 10000) == 1874);
        assertTrue(Hash.h("aaaaaaa", 10000) == 3794);
        assertTrue(Hash.h("Long Lonesome Blues", 10000) == 4635);
        assertTrue(Hash.h("Long   Lonesome Blues", 10000) == 4159);
        assertTrue(Hash.h("long Lonesome Blues", 10000) == 4667);
    }


    /**
     * Insert names and find them again; a missing name is NOT_FOUND.
     */
    public void testInsertAndFind() {
        assertEquals(0, table.size());
        assertFalse(table.insert("a", 5));
        assertFalse(table.insert("b", 6));
        assertEquals(2, table.size());
        assertEquals(5, table.find("a"));
        assertEquals(6, table.find("b"));
        assertEquals(Hash.NOT_FOUND, table.find("c"));
    }


    /**
     * With 4 slots, the second insert does not double the table, but
     * the third does (2 records is half full). Records keep working
     * after the rehash.
     */
    public void testDoubling() {
        table = new Hash(4);
        assertFalse(table.insert("a", 0));
        assertFalse(table.insert("b", 1));
        assertTrue(table.insert("c", 2));
        assertEquals(3, table.size());
        assertEquals(0, table.find("a"));
        assertEquals(1, table.find("b"));
        assertEquals(2, table.find("c"));
        systemOut().clearHistory();
        table.print();
        // 8 slots now: "a" -> 1, "b" -> 2, "c" -> 3
        assertFuzzyEquals("1: |a|\n2: |b|\n3: |c|\n", systemOut().getHistory());
    }


    /**
     * "a" and "k" both hash to slot 7 of 10, so "k" probes to slot 8.
     * After "a" is removed, "k" is still found past the tombstone, and
     * a new name ("u", also slot 7) reuses the tombstone slot.
     */
    public void testCollisionAndTombstone() {
        table.insert("a", 0);
        table.insert("k", 1);
        table.insert("q", 2);
        assertEquals(1, table.find("k"));

        assertEquals(0, table.remove("a"));
        assertEquals(2, table.size());
        assertEquals(Hash.NOT_FOUND, table.find("a"));
        assertEquals(1, table.find("k"));

        systemOut().clearHistory();
        table.print();
        assertFuzzyEquals("3: |q|\n7: TOMBSTONE\n8: |k|\n", systemOut()
            .getHistory());

        table.insert("u", 3);
        assertEquals(3, table.find("u"));
        systemOut().clearHistory();
        table.print();
        assertFuzzyEquals("3: |q|\n7: |u|\n8: |k|\n", systemOut().getHistory());
    }


    /**
     * Removing a name that is not there returns NOT_FOUND and does
     * not change the size.
     */
    public void testRemoveMissing() {
        assertEquals(Hash.NOT_FOUND, table.remove("a"));
        table.insert("a", 4);
        assertEquals(4, table.remove("a"));
        assertEquals(Hash.NOT_FOUND, table.remove("a"));
        assertEquals(0, table.size());
    }


    /**
     * Tombstones are left out when the table doubles.
     */
    public void testRehashDropsTombstones() {
        table = new Hash(4);
        table.insert("a", 0);
        table.insert("b", 1);
        table.remove("a");
        // only 1 record, so no doubling yet
        assertFalse(table.insert("c", 2));
        // 2 records, so this insert doubles to 8 slots
        assertTrue(table.insert("d", 3));
        systemOut().clearHistory();
        table.print();
        assertFuzzyEquals("2: |b|\n3: |c|\n4: |d|\n", systemOut().getHistory());
    }


    /**
     * When every slot on a name's probe path is a tombstone, the
     * search checks them all and then reports NOT_FOUND.
     */
    public void testFindAllTombstones() {
        table = new Hash(4);
        table.insert("a", 0);
        table.remove("a");
        table.insert("b", 1);
        table.remove("b");
        table.insert("c", 2);
        table.remove("c");
        table.insert("d", 3);
        table.remove("d");
        assertEquals(Hash.NOT_FOUND, table.find("e"));
        systemOut().clearHistory();
        table.print();
        assertFuzzyEquals("0: TOMBSTONE\n1: TOMBSTONE\n"
            + "2: TOMBSTONE\n3: TOMBSTONE\n", systemOut().getHistory());
    }
}
