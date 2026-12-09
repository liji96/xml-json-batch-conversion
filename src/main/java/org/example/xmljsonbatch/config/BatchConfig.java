
package org.example.xmljsonbatch.config;

import org.example.xmljsonbatch.model.Recording;
import org.example.xmljsonbatch.processor.RecordingProcessor;
import org.example.xmljsonbatch.reader.StaxRecordingReader;
import org.example.xmljsonbatch.writer.JsonRecordingWriter;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfig {
    @Bean
    @StepScope
    public StaxRecordingReader recordingReader(
            @Value("#{jobParameters['inputFile']}") String inputFile,
            @Value("${batch.mapping.recording-element}") String recordingElement,
            @Value("${batch.mapping.title-element}") String titleElement,
            @Value("${batch.mapping.artist-element}") String artistElement) {

        return new StaxRecordingReader(
                inputFile,
                recordingElement,
                titleElement,
                artistElement
        );
    }
    @Bean
    public RecordingProcessor recordingProcessor() {

        return new RecordingProcessor();
    }

    @Bean
    @StepScope
    public JsonRecordingWriter recordingWriter(
            @Value("#{jobParameters['outputFile']}") String outputFile,
            @Value("${batch.mapping.json.recordings-field:Recordings}") String recordingsField,
            @Value("${batch.mapping.json.title-field:Title}") String titleField,
            @Value("${batch.mapping.json.main-artists-field:MainArtists}") String mainArtistsField,
            @Value("${batch.mapping.json.artist-field:Artist}") String artistField) {

        return new JsonRecordingWriter(
                outputFile,
                recordingsField,
                titleField,
                mainArtistsField,
                artistField
        );
    }


    @Bean
    public Step xmlToJsonStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            StaxRecordingReader reader,
            RecordingProcessor processor,
            JsonRecordingWriter writer,
            @Value("${batch.chunk-size:100}") int chunkSize) {

        return new StepBuilder("xmlToJsonStep", jobRepository)
                .<Recording, Recording>chunk(chunkSize)
                .transactionManager(transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    @Bean
    public Job xmlToJsonJob(
            JobRepository jobRepository,
            Step xmlToJsonStep) {

        return new JobBuilder("xmlToJsonJob", jobRepository)
                .start(xmlToJsonStep)
                .build();
    }
}
