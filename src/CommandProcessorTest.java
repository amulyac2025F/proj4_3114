import student.TestCase;

/**
 * Tests for the CommandProcessor class.
 *
 * @author {Your Name Here}
 * @version {Put Something Here}
 */
public class CommandProcessorTest
    extends TestCase
{
    /** Processor under test, with hash tables of size 4 */
    private CommandProcessor processor;

    /**
     * Create a new processor before each test.
     */
    public void setUp()
    {
        processor = new CommandProcessor(4);
    }


    /**
     * Inserting a new artist and new song adds both.
     */
    public void testInsertNew()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals(
            "|Ma Rainey| is added to the Artist database.\n"
                + "|Long Lonesome Blues| is added to the Song database.\n",
            systemOut().getHistory());
    }


    /**
     * An existing artist with a new song only adds the song, and an
     * existing song with a new artist only adds the artist.
     */
    public void testInsertExistingName()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        processor.insert("Ma Rainey", "Got The Blues");
        assertFuzzyEquals(
            "|Got The Blues| is added to the Song database.\n",
            systemOut().getHistory());

        systemOut().clearHistory();
        processor.insert("Blind Lemon Jefferson", "Long Lonesome Blues");
        assertFuzzyEquals(
            "|Blind Lemon Jefferson| is added to the Artist database.\n",
            systemOut().getHistory());
    }


    /**
     * Inserting the same artist and song twice is a duplicate.
     */
    public void testInsertDuplicate()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals("|Ma Rainey<SEP>Long Lonesome Blues| "
            + "duplicates a record already in the database.\n",
            systemOut().getHistory());
    }


    /**
     * With 4 slots, the third new name doubles each table, and the
     * doubling message comes before the added message.
     */
    public void testDoubling()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Got The Blues");
        systemOut().clearHistory();
        processor.insert("Charley Patton", "Pony Blues");
        assertFuzzyEquals("Artist hash table size doubled.\n"
            + "|Charley Patton| is added to the Artist database.\n"
            + "Song hash table size doubled.\n"
            + "|Pony Blues| is added to the Song database.\n",
            systemOut().getHistory());
    }


    /**
     * Print artists and songs after doubling, with slot numbers.
     */
    public void testPrintArtistsAndSongs()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Got The Blues");
        processor.insert("Charley Patton", "Pony Blues");
        systemOut().clearHistory();
        processor.printArtists();
        processor.printSongs();
        assertFuzzyEquals("0: |Blind Lemon Jefferson|\n"
            + "6: |Charley Patton|\n"
            + "7: |Ma Rainey|\n"
            + "total artists: 3\n"
            + "0: |Got The Blues|\n"
            + "3: |Long Lonesome Blues|\n"
            + "5: |Pony Blues|\n"
            + "total songs: 3\n",
            systemOut().getHistory());
    }


    /**
     * Printing an empty database.
     */
    public void testPrintEmpty()
    {
        processor.printArtists();
        processor.printSongs();
        processor.printGraph();
        assertFuzzyEquals("total artists: 0\n"
            + "total songs: 0\n"
            + "There are 0 connected components\n"
            + "The largest connected component has 0 elements\n",
            systemOut().getHistory());
    }


    /**
     * Removing an artist that exists, then removing it again.
     */
    public void testRemoveArtist()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        processor.removeArtist("Ma Rainey");
        processor.removeArtist("Ma Rainey");
        processor.printArtists();
        assertFuzzyEquals(
            "|Ma Rainey| is removed from the Artist database.\n"
                + "|Ma Rainey| does not exist in the Artist database.\n"
                + "3: TOMBSTONE\n"
                + "total artists: 0\n",
            systemOut().getHistory());
    }


    /**
     * Removing a song that exists and one that never existed.
     */
    public void testRemoveSong()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        systemOut().clearHistory();
        processor.removeSong("Long Lonesome Blues");
        processor.removeSong("Pony Blues");
        processor.printSongs();
        assertFuzzyEquals(
            "|Long Lonesome Blues| is removed from the Song database.\n"
                + "|Pony Blues| does not exist in the Song database.\n"
                + "3: TOMBSTONE\n"
                + "total songs: 0\n",
            systemOut().getHistory());
    }


    /**
     * Graph components before and after a remove splits a component.
     */
    public void testPrintGraph()
    {
        processor.insert("Blind Lemon Jefferson", "Long Lonesome Blues");
        processor.insert("Blind Lemon Jefferson", "Got The Blues");
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.insert("Charley Patton", "Pony Blues");
        systemOut().clearHistory();
        processor.printGraph();
        assertFuzzyEquals("There are 2 connected components\n"
            + "The largest connected component has 4 elements\n",
            systemOut().getHistory());

        processor.removeSong("Long Lonesome Blues");
        systemOut().clearHistory();
        processor.printGraph();
        assertFuzzyEquals("There are 3 connected components\n"
            + "The largest connected component has 2 elements\n",
            systemOut().getHistory());
    }


    /**
     * After removing a song, inserting the same pair again adds the
     * song back instead of reporting a duplicate.
     */
    public void testReinsertAfterRemove()
    {
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        processor.removeSong("Long Lonesome Blues");
        systemOut().clearHistory();
        processor.insert("Ma Rainey", "Long Lonesome Blues");
        assertFuzzyEquals(
            "|Long Lonesome Blues| is added to the Song database.\n",
            systemOut().getHistory());
    }
}