import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.Instant;

public class ProjectStorage {
    private File file;
    private Gson gson;

    public ProjectStorage(String filename) {
        if (filename == null) {
            throw new IllegalArgumentException("Filename cannot be null.");
        }
        this.file = new File(filename); // Create a File object for the given filename
        this.gson = new GsonBuilder().registerTypeAdapter(Instant.class, new InstantAdapter()
                                                            .nullSafe()).setPrettyPrinting().create(); //This creates a Gson instance that can handle Instant objects and formats the JSON nicely.
    }

    public void saveProject(CrochetProject project) throws IOException {
        if (project == null) {
            throw new IllegalArgumentException("Project cannot be null.");
        }
        File tempFile = new File(file.getPath() + ".tmp"); // Saving as temporary so a crash can't corrupt the original file
        String json = gson.toJson(project); // Convert the project to JSON
        Files.writeString(tempFile.toPath(), json); // Write the JSON to the temporary file
        Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING); // Move the temporary file to the original file location, replacing it if it exists
    }

    public CrochetProject loadProject() throws CorruptSaveException, IOException {
        if (!file.exists()) {
            return null; // If the file doesn't exist, return null to indicate no project is loaded
            }

        String json = null; // Initialize a string to hold the JSON content of the file
        try {
            json = Files.readString(file.toPath()); // Read the content of the file as a string
        } catch (MalformedInputException e) {
            throw setAside("The save file is not readable text."); // If the file is not readable as text, set it aside and throw a CorruptSaveException
        }
        
        CrochetProject project = null; // Initialize a CrochetProject object to hold the deserialized project
        try {   
            project = gson.fromJson(json, CrochetProject.class); // Deserialize the JSON string into a CrochetProject object
        } catch (JsonParseException e) {
            throw setAside("The save file could not be read (" + e.getMessage() + ")."); // If the JSON is malformed, set it aside and throw a CorruptSaveException
        } catch (DateTimeException e) {
            throw setAside("The save file has a bad date (" + e.getMessage() + ")."); // If there is a problem with date parsing, set it aside and throw a CorruptSaveException
        }

        if (project == null || !project.isValid()) { // Check if the project is null or invalid since fromJson skips constructor validation
            throw setAside("The save file has missing or invalid data.");
        }

        return project;
    }

    // Helper method that sets aside a corrupt save file and returns a CorruptSaveException for the caller to throw.
    private CorruptSaveException setAside(String message) throws IOException {
        File backup = new File(file.getPath() + ".corrupt-" + System.currentTimeMillis()); // Create a backup file with a timestamp to avoid overwriting previous backups
        boolean moved = file.renameTo(backup); // Attempt to rename the original file to the backup file
 
        if (!moved) {
            throw new IOException("Could not set aside the damaged save file: " + file.getPath()); // If the renaming fails, throw an IOException to indicate that the file could not be set aside
        }
 
        return new CorruptSaveException(message + " A copy was kept at " + backup.getPath() + ".", backup); // Return a new CorruptSaveException with a message indicating that a copy of the corrupt file was kept at the backup location
    }
}

