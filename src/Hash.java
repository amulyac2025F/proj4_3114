/**
 * Hash table class
 *
 * @author <Put Something Here>
 * @version <Put Something Here>
 */
public class Hash {
    /** Value returned when a name is not in the table */
    public static final int NOT_FOUND = -1;
    /** Marker left in a slot after its record is removed */
    private static final Record TOMBSTONE = new Record(null, NOT_FOUND);
    /** The array of slots */
    private Record[] table;
    /** Number of records currently in the table */
    private int count;

    /**
     * Create an empty hash table.
     *
     * @param size
     *            Starting number of slots
     */
    public Hash(int size) {
        table = new Record[size];
        count = 0;
    }


    /**
     * Compute the hash function
     *
     * @param s
     *            The string that we are hashing
     * @param length
     *            Length of the hash table (needed because this method is
     *            static)
     * @return
     *         The hash function value (the home slot in the table for this key)
     */
    public static int h(String s, int length) {
        int intLength = s.length() / 4;
        long sum = 0;
        for (int j = 0; j < intLength; j++) {
            char[] c = s.substring(j * 4, (j * 4) + 4).toCharArray();
            long mult = 1;
            for (int k = 0; k < c.length; k++) {
                sum += c[k] * mult;
                mult *= 256;
            }
        }

        char[] c = s.substring(intLength * 4).toCharArray();
        long mult = 1;
        for (int k = 0; k < c.length; k++) {
            sum += c[k] * mult;
            mult *= 256;
        }
        return (int)(Math.abs(sum) % length);
    }


    /**
     * Find the graph node for a name.
     *
     * @param name
     *            Name to look up
     * @return the graph node, or NOT_FOUND
     */
    public int find(String name) {
        // slot holding the name
        int slot = findSlot(name);
        if (slot == NOT_FOUND) {
            return NOT_FOUND;
        }
        return table[slot].node;
    }


    /**
     * Insert a name and its graph node. Doubles the table first
     * if it is at least half full.
     *
     * @param name
     *            Name to insert
     * @param node
     *            Graph node for the name
     * @return true if the table doubled
     */
    public boolean insert(String name, int node) {
        // whether the table had to grow
        boolean doubled = false;
        if (count >= table.length / 2) {
            // the array before doubling
            Record[] old = table;
            table = new Record[old.length * 2];
            for (int i = 0; i < old.length; i++) {
                if (old[i] != null && old[i] != TOMBSTONE) {
                    place(old[i]);
                }
            }
            doubled = true;
        }
        place(new Record(name, node));
        count++;
        return doubled;
    }


    /**
     * Remove a name, leaving a tombstone in its slot.
     *
     * @param name
     *            Name to remove
     * @return the removed graph node, or NOT_FOUND
     */
    public int remove(String name) {
        // slot holding the name
        int slot = findSlot(name);
        if (slot == NOT_FOUND) {
            return NOT_FOUND;
        }
        // graph node being removed
        int node = table[slot].node;
        table[slot] = TOMBSTONE;
        count--;
        return node;
    }


    /**
     * Print every used slot in order.
     */
    public void print() {
        for (int i = 0; i < table.length; i++) {
            if (table[i] == TOMBSTONE) {
                System.out.println(i + ": TOMBSTONE");
            }
            else if (table[i] != null) {
                System.out.println(i + ": |" + table[i].name + "|");
            }
        }
    }


    /**
     * @return number of records in the table
     */
    public int size() {
        return count;
    }


    /**
     * Find which slot holds a name using quadratic probing.
     *
     * @param name
     *            Name to look for
     * @return the slot, or NOT_FOUND
     */
    private int findSlot(String name) {
        // home slot for the name
        int home = h(name, table.length);
        for (int i = 0; i < table.length; i++) {
            // slot checked on probe i
            int slot = (home + i * i) % table.length;
            if (table[slot] == null) {
                return NOT_FOUND;
            }
            if (table[slot] != TOMBSTONE && table[slot].name.equals(name)) {
                return slot;
            }
        }
        return NOT_FOUND;
    }


    /**
     * Put a record in the first empty or tombstone slot
     * along its probe sequence.
     *
     * @param record
     *            Record to place
     */
    private void place(Record record) {
        // home slot for the record
        int home = h(record.name, table.length);
        // probe number
        int i = 0;
        // current slot being checked
        int slot = home;
        while (table[slot] != null && table[slot] != TOMBSTONE) {
            i++;
            slot = (home + i * i) % table.length;
        }
        table[slot] = record;
    }

    /**
     * Stores a name together with its graph node.
     */
    private static class Record {
        /** The artist or song name */
        private String name;
        /** The graph node for this name */
        private int node;

        /**
         * @param name
         *            The name
         * @param node
         *            The graph node
         */
        Record(String name, int node) {
            this.name = name;
            this.node = node;
        }
    }
}
