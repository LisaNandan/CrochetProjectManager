import java.io.File;

public class CorruptSaveException extends Exception {
    private final File backupFile;

    public CorruptSaveException(String message, File backupFile) {
        super(message);
        this.backupFile = backupFile;
    }

    public File getBackupFile() {
        return backupFile; // Return the backup file that was created when the save file was found to be corrupt.
    }
    
    
}
