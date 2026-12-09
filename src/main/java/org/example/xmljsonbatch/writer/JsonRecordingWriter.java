
package org.example.xmljsonbatch.writer;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;

import org.example.xmljsonbatch.model.MainArtist;
import org.example.xmljsonbatch.model.Recording;

import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamWriter;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonRecordingWriter implements ItemStreamWriter<Recording> {

    private final String outputFile;
    private final String recordingsField;
    private final String titleField;
    private final String mainArtistsField;
    private final String artistField;

    private JsonGenerator jsonGenerator;
    private OutputStream outputStream;

    public JsonRecordingWriter(
            String outputFile,
            String recordingsField,
            String titleField,
            String mainArtistsField,
            String artistField) {

        this.outputFile = outputFile;
        this.recordingsField = recordingsField;
        this.titleField = titleField;
        this.mainArtistsField = mainArtistsField;
        this.artistField = artistField;
    }

    @Override
    public void open(ExecutionContext executionContext)
            throws ItemStreamException {

        try {
            Path path = Paths.get(outputFile);

            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            outputStream = Files.newOutputStream(
                    path,
                    java.nio.file.StandardOpenOption.CREATE,
                    java.nio.file.StandardOpenOption.TRUNCATE_EXISTING,
                    java.nio.file.StandardOpenOption.WRITE
            );

            JsonFactory factory = new JsonFactory();
            jsonGenerator = factory.createGenerator(outputStream);

            jsonGenerator.writeStartObject();
            jsonGenerator.writeArrayFieldStart(recordingsField);

        } catch (Exception e) {
            throw new ItemStreamException(
                    "Unable to open JSON output file: " + outputFile, e
            );
        }
    }

    @Override
    public void write(Chunk<? extends Recording> chunk)
            throws Exception {

        for (Recording recording : chunk) {

            jsonGenerator.writeStartObject();

            jsonGenerator.writeStringField(
                    titleField,
                    recording.title()
            );

            jsonGenerator.writeArrayFieldStart(mainArtistsField);

            if (recording.mainArtists() != null) {
                for (MainArtist artist : recording.mainArtists()) {

                    jsonGenerator.writeStartObject();

                    jsonGenerator.writeStringField(
                            artistField,
                            artist.artist()
                    );

                    jsonGenerator.writeEndObject();
                }
            }

            jsonGenerator.writeEndArray();
            jsonGenerator.writeEndObject();
        }

        jsonGenerator.flush();
    }

    @Override
    public void update(ExecutionContext executionContext)
            throws ItemStreamException {
    }

    @Override
    public void close() throws ItemStreamException {
        try {
            if (jsonGenerator != null) {
                jsonGenerator.close();
            }
        } catch (Exception e) {
            throw new ItemStreamException(
                    "Error closing JSON output file: " + outputFile, e
            );
        }
    }
}
