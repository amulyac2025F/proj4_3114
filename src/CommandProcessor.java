/**
 * Processes the insert, remove, and print commands using
 * two hash tables (artists and songs) and a graph.
 *
 * @author {Your Name Here}
 * @version {Put Something Here}
 */
public class CommandProcessor
{
    /** Hash table for artist names */
    private Hash artists;
    /** Hash table for song names */
    private Hash songs;
    /** Graph connecting artists to songs */
    private Graph graph;

    /**
     * Create a new CommandProcessor.
     *
     * @param initHashSize
     *     Starting size of each hash table
     */
    public CommandProcessor(int initHashSize)
    {
        artists = new Hash(initHashSize);
        songs = new Hash(initHashSize);
        graph = new Graph(initHashSize);
    }


    /**
     * Insert an artist and song, and connect them in the graph.
     *
     * @param artist
     *     Artist name
     * @param song
     *     Song name
     */
    public void insert(String artist, String song)
    {
        // graph node for the artist
        int artistNode = artists.find(artist);
        if (artistNode == -1) {
            artistNode = graph.newNode();
            if (artists.insert(artist, artistNode)) {
                System.out.println("Artist hash table size doubled.");
            }
            System.out.println("|" + artist
                + "| is added to the Artist database.");
        }

        // graph node for the song
        int songNode = songs.find(song);
        if (songNode == -1) {
            songNode = graph.newNode();
            if (songs.insert(song, songNode)) {
                System.out.println("Song hash table size doubled.");
            }
            System.out.println("|" + song
                + "| is added to the Song database.");
        }

        if (graph.hasEdge(artistNode, songNode)) {
            System.out.println("|" + artist + "<SEP>" + song
                + "| duplicates a record already in the database.");
        }
        else {
            graph.addEdge(artistNode, songNode);
        }
    }


    /**
     * Remove an artist from the hash table and graph.
     *
     * @param name
     *     Artist name
     */
    public void removeArtist(String name)
    {
        // graph node that was removed, or -1 if not found
        int node = artists.remove(name);
        if (node == -1) {
            System.out.println("|" + name
                + "| does not exist in the Artist database.");
        }
        else {
            graph.removeNode(node);
            System.out.println("|" + name
                + "| is removed from the Artist database.");
        }
    }


    /**
     * Remove a song from the hash table and graph.
     *
     * @param name
     *     Song name
     */
    public void removeSong(String name)
    {
        // graph node that was removed, or -1 if not found
        int node = songs.remove(name);
        if (node == -1) {
            System.out.println("|" + name
                + "| does not exist in the Song database.");
        }
        else {
            graph.removeNode(node);
            System.out.println("|" + name
                + "| is removed from the Song database.");
        }
    }


    /**
     * Print every artist and the total.
     */
    public void printArtists()
    {
        artists.print();
        System.out.println("total artists: " + artists.size());
    }


    /**
     * Print every song and the total.
     */
    public void printSongs()
    {
        songs.print();
        System.out.println("total songs: " + songs.size());
    }


    /**
     * Print the connected component info for the graph.
     */
    public void printGraph()
    {
        graph.print();
    }
}