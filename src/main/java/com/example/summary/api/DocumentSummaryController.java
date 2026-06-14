package com.example.summary.api;

import com.example.summary.service.DocumentSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentSummaryController {

    private final DocumentSummaryService documentSummaryService;

    @PostMapping(value = "/summarize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, String> summarize(@RequestPart("file") MultipartFile file) throws IOException {
        return Map.of(
                "fileName", file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename(),
                "summary", documentSummaryService.summarize(file)
        );
    }
}
