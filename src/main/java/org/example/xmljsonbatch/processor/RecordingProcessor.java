
package org.example.xmljsonbatch.processor;

import org.example.xmljsonbatch.model.MainArtist;
import org.example.xmljsonbatch.model.Recording;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.util.List;
import java.util.Locale;

public class RecordingProcessor implements ItemProcessor<Recording, Recording> {

    @Override
    public Recording process(Recording recording) {

        String uppercaseTitle = recording.title() == null
                ? null
                : recording.title().trim().toUpperCase(Locale.ROOT);

        List<MainArtist> uppercaseArtists =
                recording.mainArtists() == null
                        ? List.of()
                        : recording.mainArtists()
                        .stream()
                        .map(artist -> new MainArtist(
                                artist.artist() == null
                                        ? null
                                        : artist.artist()
                                        .trim()
                                        .toUpperCase(Locale.ROOT)
                        ))
                        .toList();

        return new Recording(uppercaseTitle, uppercaseArtists);
    }
}
