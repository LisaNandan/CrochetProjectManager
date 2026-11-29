import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.Instant;

public class InstantAdapter extends TypeAdapter<Instant> {

    
    @Override
    public void write(JsonWriter out, Instant value) throws IOException {
        out.value(value.toString()); // Write the Instant as a string in ISO-8601 format
    }

    @Override
    public Instant read(JsonReader in) throws IOException {
        return Instant.parse(in.nextString()); // Read the string and parse it back into an Instant
    }
}