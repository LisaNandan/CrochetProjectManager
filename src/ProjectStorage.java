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
        this.file = new File(filename);
        this.gson = new GsonBuilder().registerTypeAdapter(Instant.class, new InstantAdapter()
                                                            .nullSafe()).setPrettyPrinting().create();
    }

    public void saveProject(CrochetProject project) throws IOException {
        if (project == null) {
            throw new IllegalArgumentException("Project cannot be null.");
        }
        File tempFile = new File(file.getPath() + ".tmp"); // Saving as temporary so a crash can't corrupt the original file
        String json = gson.toJson(project);
        Files.writeString(tempFile.toPath(), json);
        Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public CrochetProject loadProject() throws CorruptSaveException, IOException {
        if (!file.exists()) {
            return null;
            }

        String json = null;
        try {
            json = Files.readString(file.toPath());
        } catch (MalformedInputException e) {
            throw setAside("The save file is not readable text.");
        }
        
        CrochetProject project = null;
        try {   
            project = gson.fromJson(json, CrochetProject.class);
        } catch (JsonParseException e) {
            throw setAside("The save file could not be read (" + e.getMessage() + ").");
        } catch (DateTimeException e) {
            throw setAside("The save file has a bad date (" + e.getMessage() + ").");
        }

        if (project == null || !project.isValid()) { // Check if the project is null or invalid since fromJson skips constructor validation
            throw setAside("The save file has missing or invalid data.");
        }

        return project;
    }

    // Helper method that sets aside a corrupt save file and returns a CorruptSaveException for the caller to throw.
    private CorruptSaveException setAside(String message) throws IOException {
        File backup = new File(file.getPath() + ".corrupt-" + System.currentTimeMillis());
        boolean moved = file.renameTo(backup);
 
        if (!moved) {
            throw new IOException("Could not set aside the damaged save file: " + file.getPath());
        }
 
        return new CorruptSaveException(message + " A copy was kept at " + backup.getPath() + ".", backup);
    }
}

