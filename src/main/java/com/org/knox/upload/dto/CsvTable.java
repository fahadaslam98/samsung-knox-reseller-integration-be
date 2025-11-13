package com.org.knox.upload.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * DTO representing a CSV file in a table-friendly structure:
 * - headers: the first row values, used as column names in order
 * - rows:    each subsequent row as a list of cell values aligned to headers
 */
@Schema(description = "Parsed CSV as a table: ordered headers and row values aligned to headers")
public class CsvTable {

    @Schema(description = "Ordered column headers taken from the first row")
    private List<String> headers;

    @Schema(description = "Rows of values aligned to the headers order")
    private List<List<String>> rows;

    public CsvTable() {}

    public CsvTable(List<String> headers, List<List<String>> rows) {
        this.headers = headers;
        this.rows = rows;
    }

    public List<String> getHeaders() {
        return headers;
    }

    public void setHeaders(List<String> headers) {
        this.headers = headers;
    }

    public List<List<String>> getRows() {
        return rows;
    }

    public void setRows(List<List<String>> rows) {
        this.rows = rows;
    }
}
