package com.org.knox.upload;

import com.org.knox.upload.dto.CsvTable;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Service to parse CSV files. The first row is treated as headers.
 * Returns a table-friendly structure with headers and row values.
 */
@Service
public class CsvService {

    /**
     * Parse the provided CSV file into a table DTO suitable for UI data grids.
     * @param file uploaded CSV file
     * @return CsvTable with ordered headers and rows of values
     * @throws IOException if read error occurs
     * @throws IllegalArgumentException if file is empty or lacks headers
     */
    public CsvTable parse(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file is empty");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
             CSVParser parser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setTrim(true)
                     .setIgnoreEmptyLines(true)
                     .build()
                     .parse(reader)) {

            if (parser.getHeaderMap() == null || parser.getHeaderMap().isEmpty()) {
                throw new IllegalArgumentException("CSV is missing header row");
            }

            // Preserve header order using LinkedHashMap's key order
            List<String> headers = new ArrayList<>(parser.getHeaderMap().keySet());
            List<List<String>> rows = new ArrayList<>();

            for (CSVRecord record : parser) {
                List<String> values = new ArrayList<>(headers.size());
                for (String header : headers) {
                    values.add(record.isMapped(header) ? record.get(header) : null);
                }
                rows.add(values);
            }

            return new CsvTable(headers, rows);
        }
    }
}
