import student.TestCase;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * This class was designed to test the GraphProject
 *
 * @author nira21, amulyac
 * @version 12/04/2026
 */
public class GraphProjectTest extends TestCase {
    /** Command file the tests write and then run */
    private static final String TEST_FILE = "testCommands.txt";

    // ----------------------------------------------------------
    /**
     * Read contents of a file into a string
     * 
     * @param path
     *            File name
     * @return the string
     * @throws IOException
     */
    static String readFile(String path) throws IOException {
        byte[] encoded = Files.readAllBytes(Paths.get(path));
        return new String(encoded);
    }


    /**
     * Set up the tests that follow.
     */
    public void setUp() { // Nothing needed yet

    }


    /**
     * Write commands to the test file, run the program on it, and
     * return what it printed.
     *
     * @param size
     *            Initial hash table size
     * @param commands
     *            Contents of the command file
     * @return the program's output
     * @throws IOException
     *             if the file cannot be written
     */
    private String run(String size, String commands) throws IOException {
        try (FileWriter writer = new FileWriter(TEST_FILE)) {
            writer.write(commands);
        }
        systemOut().clearHistory();
        GraphProject.main(new String[] { size, TEST_FILE });
        Files.deleteIfExists(Paths.get(TEST_FILE));
        return systemOut().getHistory();
    }


    /**
     * Example 1: This method is simply to get code coverage of the class
     * declaration.
     */
    public void testQInit() {
        GraphProject it = new GraphProject();
        assertNotNull(it);
    }


    /**
     * Example 2: This method runs on a command sample IO file
     * You will write similar test cases
     * using different text files
     *
     * @throws Exception
     */
    public void testSampleIO() throws Exception {
        // Setting up all the parameters
        String[] args = new String[2];
        args[0] = "10";
        args[1] = "SampleIO/P4_sampleInput.txt";

        // Invoke main method of our Graph Project
        GraphProject.main(args);

        // Actual output from your System console
        String actualOutput = systemOut().getHistory();

        // Expected output from file
        String expectedOutput = readFile("SampleIO/P4_sampleOutput.txt");

        // Compare the two outputs
        assertFuzzyEquals(expectedOutput, actualOutput);
    }


    /**
     * Insert commands, including a duplicate and table doubling.
     *
     * @throws IOException
     *             if the command file cannot be written
     */
    public void testInsert() throws IOException {
        String output = run("4", "insert Ma Rainey<SEP>Long Lonesome Blues\n"
            + "insert Ma Rainey<SEP>Long Lonesome Blues\n"
            + "insert Blind Lemon Jefferson<SEP>Ma Rainey's Black Bottom\n"
            + "insert Taylor Swift<SEP>Cruel Summer\n");
        assertFuzzyEquals("|Ma Rainey| is added to the Artist database.\n"
            + "|Long Lonesome Blues| is added to the Song database.\n"
            + "|Ma Rainey<SEP>Long Lonesome Blues| duplicates a "
            + "record already in the database.\n"
            + "|Blind Lemon Jefferson| is added to the Artist database.\n"
            + "|Ma Rainey's Black Bottom| is added to the Song database.\n"
            + "Artist hash table size doubled.\n"
            + "|Taylor Swift| is added to the Artist database.\n"
            + "Song hash table size doubled.\n"
            + "|Cruel Summer| is added to the Song database.\n", output);
    }


    /**
     * Remove commands for artists and songs, found and not found.
     *
     * @throws IOException
     *             if the command file cannot be written
     */
    public void testRemove() throws IOException {
        String output = run("4", "insert Ma Rainey<SEP>Long Lonesome Blues\n"
            + "remove artist Ma Rainey\n" + "remove artist Ma Rainey\n"
            + "remove song Long Lonesome Blues\n"
            + "remove song When Summer's Through\n");
        assertFuzzyEquals("|Ma Rainey| is added to the Artist database.\n"
            + "|Long Lonesome Blues| is added to the Song database.\n"
            + "|Ma Rainey| is removed from the Artist database.\n"
            + "|Ma Rainey| does not exist in the Artist database.\n"
            + "|Long Lonesome Blues| is removed from the Song database.\n"
            + "|When Summer's Through| does not exist in the Song "
            + "database.\n", output);
    }


    /**
     * All three print commands.
     *
     * @throws IOException
     *             if the command file cannot be written
     */
    public void testPrint() throws IOException {
        String output = run("10",
            "insert Blind Lemon Jefferson<SEP>Long Lonesome Blues\n"
                + "insert Ma Rainey<SEP>Ma Rainey's Black Bottom\n"
                + "print artist\n" + "print song\n" + "print graph\n");
        assertFuzzyEquals(
            "|Blind Lemon Jefferson| is added to the Artist database.\n"
                + "|Long Lonesome Blues| is added to the Song database.\n"
                + "|Ma Rainey| is added to the Artist database.\n"
                + "|Ma Rainey's Black Bottom| is added to the Song "
                + "database.\n" + "0: |Blind Lemon Jefferson|\n"
                + "7: |Ma Rainey|\n" + "total artists: 2\n"
                + "5: |Long Lonesome Blues|\n"
                + "6: |Ma Rainey's Black Bottom|\n" + "total songs: 2\n"
                + "There are 2 connected components\n"
                + "The largest connected component has 2 elements\n", output);
    }


    /**
     * Names with several spaces in a row are kept exactly.
     *
     * @throws IOException
     *             if the command file cannot be written
     */
    public void testNamesWithSpaces() throws IOException {
        String output = run("10",
            "insert Ma  Rainey<SEP>Long   Lonesome Blues\n"
                + "remove song Long   Lonesome Blues\n");
        assertFuzzyEquals("|Ma  Rainey| is added to the Artist database.\n"
            + "|Long   Lonesome Blues| is added to the Song database.\n"
            + "|Long   Lonesome Blues| is removed from the Song "
            + "database.\n", output);
        assertTrue(output.contains("|Long   Lonesome Blues|"));
    }


    /**
     * A command file that does not exist throws an exception.
     */
    public void testMissingFile() {
        Exception thrown = null;
        try {
            GraphProject.main(new String[] { "10", "noSuchFile.txt" });
        }
        catch (FileNotFoundException e) {
            thrown = e;
        }
        assertNotNull(thrown);
    }
}
