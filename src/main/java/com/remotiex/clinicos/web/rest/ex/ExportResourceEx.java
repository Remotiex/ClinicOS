package com.remotiex.clinicos.web.rest.ex;

import com.remotiex.clinicos.service.ex.ExportServiceEx;
import com.remotiex.clinicos.service.ex.ExportTypeEx;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** The clinic's data as CSV files. Authorization enforced in the service (OWNER of {clinicId}). */
@RestController
@RequestMapping("/api/ex/clinics/{clinicId}/exports")
public class ExportResourceEx {

    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);

    private final ExportServiceEx exports;

    public ExportResourceEx(ExportServiceEx exports) {
        this.exports = exports;
    }

    @GetMapping("/{type}")
    public ResponseEntity<byte[]> export(
        @PathVariable Long clinicId,
        @PathVariable ExportTypeEx type,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(defaultValue = "en") String lang
    ) {
        byte[] file = exports.export(clinicId, type, from, to, lang);
        String name = "clinicos-" + type.name().toLowerCase() + ".csv";
        return ResponseEntity.ok()
            .contentType(CSV)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(name).build().toString())
            .body(file);
    }
}
