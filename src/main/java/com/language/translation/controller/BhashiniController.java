package com.language.translation.controller;

import com.language.translation.DTO.UserRequest;
import com.language.translation.service.BhashiniTranslateService;
import com.language.translation.util.ValidationUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/bhasini")
public class BhashiniController {

    @Autowired
    private BhashiniTranslateService service;
    private static final Logger logger = LoggerFactory.getLogger(BhashiniController.class);

    @PostMapping(value = "/translate/textfile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileSystemResource> translateFile(
            @RequestParam MultipartFile file,
            @RequestParam String sourceLang,
            @RequestParam String targetLang) throws IOException {
    	
    	long startTime = System.currentTimeMillis();
    	ValidationUtils.validateTranslationParams(sourceLang, targetLang);
    	ValidationUtils.validateTextFile(file);
    	logger.info("Received file translation request at {}: {} → {}", java.time.LocalDateTime.now(), sourceLang, targetLang);
    	
        File translated = service.translateFile(file, sourceLang.toLowerCase(), targetLang.toLowerCase());
        FileSystemResource resource = new FileSystemResource(translated);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(ContentDisposition.builder("attachment")
                .filename(translated.getName())
                .build());
        logger.info("Completed file translation request received in : {} ms): {} → {}",
               (System.currentTimeMillis() - startTime), sourceLang, targetLang);
        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }
    
    @PostMapping(value = "/translate/excelfile", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileSystemResource> translateExcelFile(
            @RequestParam MultipartFile file,
            @RequestParam String sourceLang,
            @RequestParam String targetLang) throws IOException {

        long startTime = System.currentTimeMillis();
        ValidationUtils.validateTranslationParams(sourceLang, targetLang);
        ValidationUtils.validateExcelFile(file);
        logger.info("Received Excel translation request at {}: {} → {}",
                java.time.LocalDateTime.now(), sourceLang, targetLang);

        File translated = service.translateExcel(file, sourceLang.toLowerCase(), targetLang.toLowerCase());
        FileSystemResource resource = new FileSystemResource(translated);

        HttpHeaders headers = new HttpHeaders();

        // Detect MIME type by extension
        String fileName = translated.getName().toLowerCase();
        String mimeType;

        if (fileName.endsWith(".xlsx")) {
            mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        } else if (fileName.endsWith(".xls")) {
            mimeType = "application/vnd.ms-excel";
        } else {
            mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE; 
        }

        headers.setContentType(MediaType.parseMediaType(mimeType));

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(translated.getName())
                        .build()
        );

        logger.info("Completed Excel translation in {} ms: {} → {}",
                (System.currentTimeMillis() - startTime), sourceLang, targetLang);

        return new ResponseEntity<>(resource, headers, HttpStatus.OK);
    }


    @PostMapping("/translate/text")
    public ResponseEntity<String> translateText(@RequestBody UserRequest req) {
    	
    	long startTime = System.currentTimeMillis();    	
        String text = req.getText();
        String sourceLang = req.getSourceLang();
        String targetLang = req.getTargetLang();      
        ValidationUtils.validateTranslationParams(sourceLang, targetLang);
        if (text == null) {
        	logger.error("Missing text/sourceLang/targetLang at {}", 
                    java.time.LocalDateTime.now());
            return ResponseEntity.badRequest().body("Missing input text to be translated");
        }
        logger.info("Received text translation request at {}: {} → {}", java.time.LocalDateTime.now(), sourceLang, targetLang);
        String output = service.translateText(sourceLang.toLowerCase(),targetLang.toLowerCase(), text);
        logger.info("Completed text translation request received in : {} ms): {} → {}",
                (System.currentTimeMillis() - startTime), sourceLang, targetLang);
        return ResponseEntity.ok(output);
    }

    
 // Catch-all for any other exception
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", "error");
        error.put("message", "Unexpected error: " + ex.getMessage());
        logger.error("Unhandled exception occurred at {}: {}", 
                java.time.LocalDateTime.now(), ex.getMessage(), ex);
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
