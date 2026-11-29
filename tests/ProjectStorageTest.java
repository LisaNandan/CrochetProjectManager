import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
 
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
 
import static org.junit.jupiter.api.Assertions.*;
 
public class ProjectStorageTest {
    @TempDir
    Path tempDir;
 
    private Path saveFile() {
        return tempDir.resolve("project.json");
    }
 
    @Test
    void loadReturnsNullWhenThereIsNoFile() throws Exception {
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
        assertNull(storage.loadProject());
    }
 
    @Test
    void savedProjectLoadsBackTheSame() throws Exception {
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
        CrochetProject original = new CrochetProject("Blanket");
        original.incrementRow();
        original.addNote("first note");
 
        storage.saveProject(original);
        CrochetProject loaded = storage.loadProject();
 
        assertEquals("Blanket", loaded.getName());
        assertEquals(2, loaded.getRowNum());
        assertEquals(1, loaded.getNotes().size());
        assertEquals("first note", loaded.getNotes().get(0).getContent());
        assertEquals(original.getNotes().get(0).getCreatedAt(), loaded.getNotes().get(0).getCreatedAt());
    }
 
    @Test
    void fileWithBadDateIsSetAside() throws Exception {
        Files.writeString(saveFile(), """
                {"rowNum":1,"projName":"Blanket","notes":[{"rowNum":1,"content":"x","createdAt":"banana"}]}
                """);
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void fileWithNegativeRowNumIsSetAside() throws Exception {
        Files.writeString(saveFile(), """
                {"rowNum":-3,"projName":"Blanket","notes":[{"rowNum":1,"content":"x","createdAt":"2024-06-01T12:00:00Z"}]}
                """);
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void fileWithNoNotesKeyIsSetAside() throws Exception {
        Files.writeString(saveFile(), """
                {"rowNum":1,"projName":"Blanket"}
                """);
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void fileWithNoteMissingItsDateIsSetAside() throws Exception {
        Files.writeString(saveFile(), """
                {"rowNum":1,"projName":"Blanket","notes":[{"rowNum":1,"content":"x"}]}
                """);
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void emptyFileIsSetAside() throws Exception {
        Files.writeString(saveFile(), "");
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void plainTextFileIsSetAside() throws Exception {
        Files.writeString(saveFile(), "hello");
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        assertFalse(Files.exists(saveFile()));
        assertTrue(e.getBackupFile().exists());
    }
 
    @Test
    void setAsideCopyContainsOriginalText() throws Exception {
        String originalText = "hello";
        Files.writeString(saveFile(), originalText);
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
 
        CorruptSaveException e = assertThrows(CorruptSaveException.class, () -> storage.loadProject());
 
        String backupText = Files.readString(e.getBackupFile().toPath());
        assertEquals(originalText, backupText);
    }
 
    @Test
    void savingOverExistingFileReplacesIt() throws Exception {
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
        CrochetProject firstProject = new CrochetProject("First");
        storage.saveProject(firstProject);
 
        CrochetProject secondProject = new CrochetProject("Second");
        storage.saveProject(secondProject);
 
        CrochetProject loaded = storage.loadProject();
        assertEquals("Second", loaded.getName());
    }
 
    @Test
    void noTmpFileLeftBehind() throws Exception {
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
        CrochetProject project = new CrochetProject("Test");
        storage.saveProject(project);
 
        // The folder should hold only the save file itself, whatever the temporary file is called.
        assertTrue(Files.exists(saveFile()));
        try (Stream<Path> filesInFolder = Files.list(tempDir)) {
            assertEquals(1, filesInFolder.count());
        }
    }
 
    @Test
    void saveProjectNullThrows() {
        ProjectStorage storage = new ProjectStorage(saveFile().toString());
        assertThrows(IllegalArgumentException.class, () -> storage.saveProject(null));
    }
 
    @Test
    void constructorWithNullFilenameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new ProjectStorage(null));
    }
}
 