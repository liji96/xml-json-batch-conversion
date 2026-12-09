package org.example.xmljsonbatch;

import org.example.xmljsonbatch.model.MainArtist;
import org.example.xmljsonbatch.model.Recording;
import org.example.xmljsonbatch.processor.RecordingProcessor;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecordingProcessorTests {

    @Test
    void convertsTitleAndArtistToUppercase() {
        Recording recording = new Recording(
                "My Test Song",
                List.of(new MainArtist("Test Performer"))
        );

        RecordingProcessor processor = new RecordingProcessor();

        Recording result = processor.process(recording);

        assertEquals("MY TEST SONG", result.title());
        assertEquals("TEST PERFORMER", result.mainArtists().get(0).artist());
    }
}

