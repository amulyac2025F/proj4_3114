import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

// -------------------------------------------------------------------------
/**
 * Usage: java GraphProject <init-hash-size> <command-file>
 *
 * @author {Your Name Here}
 * @version {Put Something Here}
 *
 */

/*
 * On my honor:
 *
 * - I have not used source code obtained from another
 *   current or former student, or any other unauthorized
 *   source, either modified or unmodified.
 *
 * - All source code and documentation used in my program
 *   is either my original work, was derived by me from
 *   the source code published in the textbook for this
 *   course, or was developed with assistance disclosed
 *   below in accordance with course policies.
 *
 * - I have not discussed coding details about this
 *   project with anyone other than my partner (in the
 *   case of a joint submission), instructor, ACM/UPE
 *   tutors, or the TAs assigned to this course.
 *   I understand that I may discuss the concepts of
 *   this program with other students, and that another
 *   student may help me debug my program so long as
 *   neither of us writes anything during the discussion
 *   or modifies any computer file during the discussion.
 *   I have violated neither the spirit nor letter of
 *   this restriction.
 *
 * - Regarding the use of generative AI tools or other
 *   assistance, I declare ONE of the following:
 *
 *   OPTION 1: No Assistance
 *
 *   I have not used any assistance for this assignment
 *   beyond the resources explicitly permitted by the
 *   course policies.
 *
 *   OPTION 2: Assistance Disclosure
 *
 *   During the preparation of this assignment,
 *   [student name] used [tool name] in [specific parts
 *   of the assignment] for [specific purpose].
 *
 *   After using this tool, I/we reviewed and edited
 *   the content as needed to ensure its accuracy and
 *   take full responsibility for the submitted work
 *   in relation to grading.
 *
 *   I understand that I am responsible for being able
 *   to complete and explain this work without the use
 *   of assistance.
 *
 * - I understand that disclosing the use of a tool
 *   does not automatically make its use authorized.
 *   All assistance must comply with the course's
 *   academic integrity policies.
 */

public class GraphProject
    	{
    	    /** Position of the initial hash size in args */
    	    private static final int HASH_SIZE_ARG = 0;
    	    /** Position of the command file name in args */
    	    private static final int FILE_ARG = 1;
    	    /** Separator between artist and song in an insert */
    	    private static final String SEP = "<SEP>";

    	    /**
    	     * @param args
    	     *     Command line parameters
    	     * @throws FileNotFoundException 
    	     
    	     */
    	    public static void main(String[] args) throws FileNotFoundException
    	        
    	    {
    	        // handles the hash tables and graph
    	        CommandProcessor controller =
    	            new CommandProcessor(Integer.parseInt(args[HASH_SIZE_ARG]));
    	        // reads the command file
    	        Scanner scanner = new Scanner(new File(args[FILE_ARG]));

    	        while (scanner.hasNextLine()) {
    	            // current line split into the command word and the rest
    	            String[] parts = scanner.nextLine().split(" ", 2);

    	            if (parts[0].equals("insert")) {
    	                // artist and song names
    	                String[] names = parts[1].split(SEP);
    	                controller.insert(names[0], names[1]);
    	            }
    	            else if (parts[0].equals("remove")) {
    	                // type (artist or song) and the name
    	                String[] target = parts[1].split(" ", 2);
    	                if (target[0].equals("artist")) {
    	                    controller.removeArtist(target[1]);
    	                }
    	                else {
    	                    controller.removeSong(target[1]);
    	                }
    	            }
    	            else if (parts[1].equals("artist")) {
    	                controller.printArtists();
    	            }
    	            else if (parts[1].equals("song")) {
    	                controller.printSongs();
    	            }
    	            else {
    	                controller.printGraph();
    	            }
    	        }
    	        scanner.close();
    	    }
}

    	
    

