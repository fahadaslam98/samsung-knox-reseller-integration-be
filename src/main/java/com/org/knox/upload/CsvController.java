package com.org.knox.upload;

import com.org.knox.common.api.ApiResponse;
import com.org.knox.upload.dto.CsvTable;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Controller to handle CSV uploads. It parses the uploaded CSV and returns the
 * data in a table-friendly structure with headers and rows.
 */
@RestController
@RequestMapping("/api/upload")
@Tag(name = "Upload", description = "Endpoints for uploading files")
@SecurityRequirement(name = "bearer-jwt")
public class CsvController {

    private final CsvService csvService;

    public CsvController(CsvService csvService) {
        this.csvService = csvService;
    }

    @PostMapping(path = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    @Operation(
            summary = "Upload a CSV file and get a table back",
            description = "Accepts a CSV file where the first row is the header and returns headers + rows suitable for rendering a table.")
    public ResponseEntity<ApiResponse<CsvTable>> uploadCsv(
            @Parameter(description = "CSV file to upload", required = true)
            @RequestPart("file") MultipartFile file,
            jakarta.servlet.http.HttpServletRequest request
    ) throws IOException {
        // Basic filename check (content-type often unreliable for CSV)
        String filename = file != null ? file.getOriginalFilename() : null;
        if (filename == null || !(filename.toLowerCase().endsWith(".csv"))) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Please upload a .csv file");
        }
        CsvTable table = csvService.parse(file);
        ApiResponse<CsvTable> body = ApiResponse.of(table, request.getRequestURI());
        return ResponseEntity.ok(body);
    }
}
