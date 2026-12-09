# XML to JSON Batch Conversion

## About the Project

This project was developed as part of a Java assignment. The main goal is to read recording details from an XML file and convert them into JSON format.

The application uses Spring Batch to process the records. It also converts the recording title and artist names to uppercase before writing them to the output file.

One of the main requirements was to handle large XML files without loading the entire file into memory. For this, I used StAX to read the XML file and Jackson's streaming API to write the JSON output.

## Technologies Used

- Java 21
- Spring Boot
- Spring Batch
- Maven
- StAX
- Jackson
- H2 Database
- JUnit 5

## How It Works

The application follows a simple batch processing flow:

1. Reads the XML file using StAX.
2. Extracts the recording title and artist names.
3. Converts the title and artist names to uppercase.
4. Processes records in chunks using Spring Batch.
5. Writes the processed records into a JSON file.

## Sample Input

The application reads recording details from these XML elements:

- `RECORDING`
- `RECORDING-TITLE-COLLECTING-SOCIETY`
- `MAIN-ARTIST-NAME-COLLECTING-SOCIETY`

## Sample Output

The output JSON looks like this:

```json
{
  "Recordings": [
    {
      "Title": "ZOVI ME NA PICE 2019",
      "MainArtists": [
        {
          "Artist": "JANA"
        }
      ]
    }
  ]
}
```

## Project Structure

- `config` – Contains the Spring Batch job and step configuration.
- `model` – Contains the Recording and MainArtist models.
- `reader` – Reads recording data from the XML file.
- `processor` – Converts titles and artist names to uppercase.
- `writer` – Writes the processed records into JSON.
- `input` – Contains the sample XML input file.

## How to Run

### Requirements

- Java 21 or later
- Maven

### Build the Project

On Windows, run:

```powershell
.\mvnw.cmd clean package
```

### Run the Application

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--input=input/recordings.xml --output=output/recordings.json"
```

The output JSON file will be created at the specified location.

## Configuration

The input and output file paths can be provided as command-line arguments.

The XML element names and JSON field names can also be changed in `application.properties`, without changing the Java code.

## Testing

I tested the application with the sample XML file and also with a larger XML file containing 100,000 recording entries.

I added JUnit tests to check application startup and the uppercase conversion logic.

The Maven test build completed successfully.

## Author

Liji
