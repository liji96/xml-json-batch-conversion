package org.example.xmljsonbatch.model;

import java.util.List;

public record Recording(
        String title,
        List<MainArtist> mainArtists
) {
}
