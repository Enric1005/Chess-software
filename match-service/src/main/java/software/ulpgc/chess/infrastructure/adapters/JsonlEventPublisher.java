package software.ulpgc.chess.infrastructure.adapters;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import software.ulpgc.chess.architecture.model.events.DomainEvent;
import software.ulpgc.chess.architecture.ports.Clock;
import software.ulpgc.chess.architecture.ports.EventPublisher;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class JsonlEventPublisher implements EventPublisher {
    private static final System.Logger logger = System.getLogger(JsonlEventPublisher.class.getName());
    private static final DateTimeFormatter dayFormat = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC);

    private final Path root;
    private final String service;
    private final Clock clock;
    private final Gson gson;

    public JsonlEventPublisher(Path root, String service, Clock clock) {
        this.root = root;
        this.service = service;
        this.clock = clock;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Instant.class, (JsonSerializer<Instant>) (instant, type, context) -> new JsonPrimitive(instant.toString()))
                .create();
    }

    @Override
    public synchronized void publish(DomainEvent event) {
        try {
            append(fileFor(clock.now()), lineOf(event));
        } catch (IOException exception) {
            logger.log(System.Logger.Level.ERROR, "No se pudo publicar el evento " + event.type(), exception);
        }
    }

    private Path fileFor(Instant now) {
        return root.resolve(service).resolve(dayFormat.format(now) + ".jsonl");
    }

    private String lineOf(DomainEvent event) {
        JsonObject line = new JsonObject();
        line.addProperty("type", event.type());
        line.addProperty("occurredAt", event.occurredAt().toString());
        line.addProperty("service", service);
        line.add("data", dataOf(event));
        return line + "\n";
    }

    private JsonObject dataOf(DomainEvent event) {
        JsonObject data = gson.toJsonTree(event).getAsJsonObject();
        data.remove("occurredAt");
        return data;
    }

    private void append(Path file, String line) throws IOException {
        Files.createDirectories(file.getParent());
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND);
             FileLock lock = channel.lock()) {
            channel.write(ByteBuffer.wrap(line.getBytes(StandardCharsets.UTF_8)));
        }
    }
}
