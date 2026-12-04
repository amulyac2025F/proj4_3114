import student.TestCase;

/**
 * Tests for the CommandProcessor class.
 *
 * @author nira21, amulyac
 * @version {Put Something Here}
 */
public class CommandProcessorTest extends TestCase {
    /** Processor under test, with hash tables of size 4 */
    private CommandProcessor processor;

    /**
     * Create a new processor before each test.
     */
    public void setUp() {
        processor = new CommandProcessor(4);
    }


    /**
     * Inserting a new artist and new song adds both.
     */
    public void testInsertNew() {
        // both names are new, so both should print an added message
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals("|Ma Rainey| is added to the Artist database.\n"
            + "|Long Lonesome Blues| is added to the Song database.\n",
            systemOut().getHistory());
    }


    /**
     * Making sure that an existing artist with a new song only adds the
     * song, and an existing song with a new artist only adds the artist.
     */
    public void testInsertExistingName() {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        // artist already exists, so only the song is added
        processor.insert("Ma Rainey", "Ma Rainey's Black Bottom");
        assertFuzzyEquals(
            "|Ma Rainey's Black Bottom| is added to the Song database.\n",
            systemOut().getHistory());

        systemOut().clearHistory();
        // song already exists, so only the artist is added
        processor.insert("Blind Lemon Jefferson", "Long Lonesome Blues");
        assertFuzzyEquals(
            "|Blind Lemon Jefferson| is added to the Artist database.\n",
            systemOut().getHistory());
    }


    /**
     * Testing that inserting the same artist and song twice is a
     * duplicate.
     */
    public void testInsertDuplicate() {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        // same pair again, the edge already exists, so nothing is added
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals("|Ma Rainey<SEP>Long Lonesome Blues| "
            + "duplicates a record already in the database.\n", systemOut()
                .getHistory());
    }


    /**
     * With 4 slots, the third new name doubles each table, and the
     * doubling message comes before the added message.
     */
    public void testDoubling() {
        // fill each table to half full (2 of 4 slots)
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Fixin' To Die Blues");
        systemOut().clearHistory();
        // third insert should double both tables before adding
        processor.insert("Taylor Swift", "Cruel Summer");
        assertFuzzyEquals("Artist hash table size doubled.\n"
            + "|Taylor Swift| is added to the Artist database.\n"
            + "Song hash table size doubled.\n"
            + "|Cruel Summer| is added to the Song database.\n", systemOut()
                .getHistory());
    }


    /**
     * Print artists and songs after doubling, with slot numbers.
     */
    public void testPrintArtistsAndSongs() {
        // three inserts cause both tables to double to 8 slots
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Fixin' To Die Blues");
        processor.insert("Taylor Swift", "Cruel Summer");
        systemOut().clearHistory();
        // names should print in slot order after rehashing
        processor.printArtists();
        processor.printSongs();
        assertFuzzyEquals("0: |Blind Lemon Jefferson|\n" + "2: |Taylor Swift|\n"
            + "7: |Ma Rainey|\n" + "total artists: 3\n"
            + "3: |Long Lonesome Blues|\n" + "4: |Cruel Summer|\n"
            + "5: |Fixin' To Die Blues|\n" + "total songs: 3\n", systemOut()
                .getHistory());
    }


    /**
     * Printing an empty database.
     */
    public void testPrintEmpty() {
        // nothing here is inserted, so totals and components should all be 0
        processor.printArtists();
        processor.printSongs();
        processor.printGraph();
        assertFuzzyEquals("total artists: 0\n" + "total songs: 0\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n", systemOut()
                .getHistory());
    }


    /**
     * Removing an artist that exists, then removing it again.
     */
    public void testRemoveArtist() {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        // first remove works, second fails since it's gone
        processor.removeArtist("Ma Rainey");
        processor.removeArtist("Ma Rainey");
        // removed slot should print as TOMBSTONE and total drops to 0
        processor.printArtists();
        assertFuzzyEquals("|Ma Rainey| is removed from the Artist database.\n"
            + "|Ma Rainey| does not exist in the Artist database.\n"
            + "3: TOMBSTONE\n" + "total artists: 0\n", systemOut()
                .getHistory());
    }


    /**
     * This tests removing a song that exists and one that never existed.
     */
    public void testRemoveSong() {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        // remove a real song, then one that was never inserted
        processor.removeSong("Long Lonesome Blues");
        processor.removeSong("Sleepy");
        // removed slot should print as TOMBSTONE
        processor.printSongs();
        assertFuzzyEquals(
            "|Long Lonesome Blues| is removed from the Song database.\n"
                + "|Sleepy| does not exist in the Song database.\n"
                + "3: TOMBSTONE\n" + "total songs: 0\n", systemOut()
                    .getHistory());
    }


    /**
     * Graph components before and after a remove splits a component.
     */
    public void testPrintGraph() {
        processor.insert("Blind Lemon Jefferson", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Fixin' To Die Blues");
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Olivia Rodrigo", "vampire");
        systemOut().clearHistory();
        processor.printGraph();
        assertFuzzyEquals("There are 2 connected components\n"
            + "The largest connected component has 4 elements\n", systemOut()
                .getHistory());

        // removing the shared song splits ma rainey
        processor.removeSong("Long Lonesome Blues");
        systemOut().clearHistory();
        processor.printGraph();
        assertFuzzyEquals("There are 3 connected components\n"
            + "The largest connected component has 2 elements\n", systemOut()
                .getHistory());
    }


    /**
     * After removing a song, inserting the same pair again adds the
     * song back instead of reporting a duplicate.
     */
    public void testReinsertAfterRemove() {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        // removing the song removes its edge to rainey
        processor.removeSong("Long Lonesome Blues");
        systemOut().clearHistory();
        // inserting the pair again adds the song, not a dupe
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals(
            "|Long Lonesome Blues| is added to the Song database.\n",
            systemOut().getHistory());
    }
}
