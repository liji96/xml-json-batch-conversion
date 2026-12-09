
package org.example.xmljsonbatch.config;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobRunnerConfig {

    @Bean
    public ApplicationRunner runBatchJob(
            JobOperator jobOperator,
            Job xmlToJsonJob) {

        return args -> {

            String inputFile = args.containsOption("input")
                    ? args.getOptionValues("input").get(0)
                    : "input/recordings.xml";

            String outputFile = args.containsOption("output")
                    ? args.getOptionValues("output").get(0)
                    : "output/recordings.json";

            JobParameters jobParameters = new JobParametersBuilder()
                    .addString("inputFile", inputFile)
                    .addString("outputFile", outputFile)
                    .addLong("run.id", System.currentTimeMillis())
                    .toJobParameters();

            var jobExecution = jobOperator.start(xmlToJsonJob, jobParameters);

            if (jobExecution.getStatus().isUnsuccessful()) {
                throw new IllegalStateException(
                        "Batch job failed. Status: " + jobExecution.getStatus()
                );
            }
        };
    }
}
