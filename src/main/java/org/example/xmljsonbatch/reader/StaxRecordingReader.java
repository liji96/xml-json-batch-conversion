
package org.example.xmljsonbatch.reader;

import org.example.xmljsonbatch.model.MainArtist;
import org.example.xmljsonbatch.model.Recording;

import org.springframework.batch.infrastructure.item.ExecutionContext;
import org.springframework.batch.infrastructure.item.ItemStreamException;
import org.springframework.batch.infrastructure.item.ItemStreamReader;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class StaxRecordingReader implements ItemStreamReader<Recording> {

    private final String inputFile;
    private final String recordingElement;
    private final String titleElement;
    private final String artistElement;

    private InputStream inputStream;
    private XMLStreamReader xmlReader;

    public StaxRecordingReader(
            String inputFile,
            String recordingElement,
            String titleElement,
            String artistElement) {

        this.inputFile = inputFile;
        this.recordingElement = recordingElement;
        this.titleElement = titleElement;
        this.artistElement = artistElement;
    }

    @Override
    public void open(ExecutionContext executionContext)
            throws ItemStreamException {

        try {
            XMLInputFactory factory = XMLInputFactory.newFactory();

            factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
            factory.setProperty(
                    "javax.xml.stream.isSupportingExternalEntities",
                    false
            );

            inputStream = new FileInputStream(inputFile);
            xmlReader = factory.createXMLStreamReader(inputStream);

        } catch (Exception e) {
            throw new ItemStreamException(
                    "Unable to open XML file: " + inputFile, e
            );
        }
    }

    @Override
    public Recording read() throws Exception {

        if (xmlReader == null) {
            return null;
        }

        while (xmlReader.hasNext()) {

            int event = xmlReader.next();

            if (event == XMLStreamConstants.START_ELEMENT
                    && recordingElement.equals(xmlReader.getLocalName())) {

                return readRecording();
            }
        }

        return null;
    }

    private Recording readRecording() throws XMLStreamException {

        String title = null;
        List<MainArtist> artists = new ArrayList<>();

        while (xmlReader.hasNext()) {

            int event = xmlReader.next();

            if (event == XMLStreamConstants.START_ELEMENT) {

                String elementName = xmlReader.getLocalName();

                if (titleElement.equals(elementName)) {

//                    title = xmlReader.getElementText().trim();
                    title = xmlReader.getElementText()
                            .replaceAll("\\s+", " ")
                            .trim();

                } else if (artistElement.equals(elementName)) {
                    artists.add(new MainArtist(
                            xmlReader.getElementText()
                                    .replaceAll("\\s+", " ")
                                    .trim()
                    ));
                }

            } else if (event == XMLStreamConstants.END_ELEMENT
                    && recordingElement.equals(xmlReader.getLocalName())) {

                return new Recording(title, artists);
            }
        }

        throw new XMLStreamException(
                "Unexpected end of XML inside " + recordingElement
        );
    }

    @Override
    public void update(ExecutionContext executionContext)
            throws ItemStreamException {
    }

    @Override
    public void close() throws ItemStreamException {

        try {
            if (xmlReader != null) {
                xmlReader.close();
            }

            if (inputStream != null) {
                inputStream.close();
            }

        } catch (Exception e) {
            throw new ItemStreamException(
                    "Error closing XML input", e
            );
        }
    }
}
