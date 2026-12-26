package com.language.translation.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.language.translation.DTO.*;
import com.language.translation.util.ConfigFileReader;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

@Service
public class BhashiniTranslateService {

	private static final Logger logger = LoggerFactory.getLogger(BhashiniTranslateService.class);

	@Value("${bhasini.user.id}")
	private String userId;

	@Value("${bhasini.ulca.api.key}")
	private String ulcaApiKey;

	@Value("${bhasini.api.token}")
	private String authToken;

	private final RestTemplate restTemplate = new RestTemplate();
	private final ObjectMapper objectMapper = new ObjectMapper();
	private final ConfigFileReader configReader;
	private final Map<String, BhasiniPipelineResponse> pipelineCache = new HashMap<>();

	public BhashiniTranslateService(ConfigFileReader configReader) {
		this.configReader = configReader;
	}

	/**
	 * Translate uploaded file line by line in batches
	 */
	@CircuitBreaker(name = "bhashini", fallbackMethod = "fallback")
    @RateLimiter(name = "bhashini")
	public File translateFile(MultipartFile inputFile, String sourceLang, String targetLang) throws IOException {

	    File tempInputFile = File.createTempFile("input-", ".txt");
	    inputFile.transferTo(tempInputFile);

	    File outputFile = new File(tempInputFile.getParent(), "translated_" + UUID.randomUUID() + ".txt");

	    logger.info("Starting translation for file: {}, {} → {}",
	            inputFile.getOriginalFilename(), sourceLang, targetLang);

	    try (BufferedReader reader = new BufferedReader(new FileReader(tempInputFile));
	         BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

	        String line;
	        int lineCount = 0;

	        while ((line = reader.readLine()) != null) {
	            lineCount++;

	            // Skip empty lines
	            if (line.trim().isEmpty()) {
	                writer.newLine();
	                continue;
	            }

	            // Translate ONE line at a time
	            String translatedLine = translateBatch(line, sourceLang, targetLang);

	            // Optional: Clean-up or transformations if needed
	            if (translatedLine != null) {
	                translatedLine = translatedLine.replace("\n", " "); // avoid accidental break
	            }

	            writer.write(translatedLine != null ? translatedLine : "");
	            writer.newLine();

	            if (lineCount % 100 == 0) {
	                logger.info("Translated {} lines...", lineCount);
	            }
	        }

	    } catch (IOException e) {
	        logger.error("Error processing file {}: {}", inputFile.getOriginalFilename(), e.getMessage(), e);
	        throw e;
	    }

	    logger.info("File translation completed: {}", outputFile.getAbsolutePath());
	    return outputFile;
	}


	/**
	 * Translate a single text string
	 */
	@CircuitBreaker(name = "bhashini", fallbackMethod = "fallback")
    @RateLimiter(name = "bhashini")
	public String translateText(String sourceLang, String targetLang, String text) {
		logger.debug("Translating text: {} → {}: {}", sourceLang, targetLang, text);
		return translateBatch(text, sourceLang, targetLang);
	}

	/**
	 * Core batch translation logic
	 */
	private String translateBatch(String text, String sourceLang, String targetLang) {
		try {
			// Fetch pipeline configuration
			String key = sourceLang + "-" + targetLang;

	        // Check cache first
	        BhasiniPipelineResponse pipeline = pipelineCache.get(key);

	        // If not present => fetch & store
	        if (pipeline == null) {
	            pipeline = fetchPipelineConfig(sourceLang, targetLang);
	            if (pipeline != null) {
	                pipelineCache.put(key, pipeline);
	                logger.info("Pipeline cached for key: {}", key);
	            }
	        }

			if (pipeline == null || pipeline.getPipelineResponseConfig().isEmpty()) {
				logger.warn("No pipeline configuration found. Returning original text.");
				return text;
			}

			String serviceId = pipeline.getPipelineResponseConfig().get(0).getConfig().get(0).getServiceId();
			String modelId = pipeline.getPipelineResponseConfig().get(0).getConfig().get(0).getModelId();
			String callbackUrl = pipeline.getPipelineInferenceAPIEndPoint().getCallbackUrl();
			String apiKeyValue = pipeline.getPipelineInferenceAPIEndPoint().getInferenceApiKey().getValue();

			// Build translation request
			objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
			BhasiniRequest request = new BhasiniRequest(text, sourceLang, targetLang);
			request.getPipelineTasks().get(0).getConfig().setServiceId(serviceId);
			request.getPipelineTasks().get(0).getConfig().setModelId(modelId);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", apiKeyValue);

			HttpEntity<BhasiniRequest> entity = new HttpEntity<>(request, headers);

			logger.debug("Sending translation request to {} with headers {}", callbackUrl, headers);
			ResponseEntity<BhasiniResponse> response = restTemplate.exchange(
					callbackUrl, HttpMethod.POST, entity, BhasiniResponse.class);

			if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
				List<BhasiniResponse.PipelineResponse.Output> outputs =
						response.getBody().getPipelineResponse().get(0).getOutput();
				if (!outputs.isEmpty()) {
					logger.debug("Translation successful for text batch");
					return outputs.get(0).getTarget().trim();
				}
			}
		} catch (Exception e) {
			logger.error("Translation error for {} → {}: {}", sourceLang, targetLang, e.getMessage(), e);
		}
		return text;
	}

	/**
	 * Fetch valid pipeline configuration for the language pair
	 */
	private BhasiniPipelineResponse fetchPipelineConfig(String sourceLang, String targetLang) {
		for (String pipelineId : configReader.getPipelineIds()) {
			try {
				logger.debug("Trying pipeline ID {} for {} → {}", pipelineId, sourceLang, targetLang);

				Map<String, Object> reqBody = Map.of(
						"pipelineTasks", List.of(Map.of(
								"taskType", "translation",
								"config", Map.of("language", Map.of(
										"sourceLanguage", sourceLang,
										"targetLanguage", targetLang)))),
						"pipelineRequestConfig", Map.of("pipelineId", pipelineId)
						);

				HttpHeaders headers = new HttpHeaders();
				headers.setContentType(MediaType.APPLICATION_JSON);
				headers.set("userID", userId);
				headers.set("ulcaApiKey", ulcaApiKey);

				HttpEntity<Map<String, Object>> entity = new HttpEntity<>(reqBody, headers);

				ResponseEntity<BhasiniPipelineResponse> response = restTemplate.exchange(
						configReader.getPipelineUrl(), HttpMethod.POST, entity, BhasiniPipelineResponse.class);

				if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
					logger.info("Valid pipeline found: {} for {} → {}", pipelineId, sourceLang, targetLang);
					return response.getBody();
				}
			} catch (Exception e) {
				logger.warn("Pipeline {} not valid: {}", pipelineId, e.getMessage());
			}
		}

		logger.warn("No valid pipeline found for {} → {}", sourceLang, targetLang);
		return null;
	}
	
	@CircuitBreaker(name = "bhashini", fallbackMethod = "fallback")
    @RateLimiter(name = "bhashini")
	public File translateExcel(MultipartFile excelFile, String sourceLang, String targetLang) throws IOException {

	    logger.info("Starting Excel translation: {} ({} → {})",
	            excelFile.getOriginalFilename(), sourceLang, targetLang);

	    File tempInput = File.createTempFile("excel-input-", ".xlsx");
	    excelFile.transferTo(tempInput);

	    File outputFile = new File(tempInput.getParent(), "translated_" + UUID.randomUUID() + ".xlsx");

	    try (FileInputStream fis = new FileInputStream(tempInput);
	         XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

	        for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
	            XSSFSheet sheet = workbook.getSheetAt(s);

	            for (Row row : sheet) {
	                for (Cell cell : row) {

	                    // Translate only string cells
	                    if (cell.getCellType() == CellType.STRING) {

	                        String original = removeZeroWidth(cell.getStringCellValue().trim());
	                        if (original.isEmpty()) continue;

	                        // ONE-BY-ONE Translation (SAFE)
	                        String translated = translateBatch(original, sourceLang, targetLang);

	                        if (translated == null || translated.isBlank()) {
	                            translated = original;
	                        }

	                        cell.setCellValue(translated);
	                    }
	                }
	            }
	        }

	        // Save updated workbook
	        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
	            workbook.write(fos);
	        }

	    } catch (Exception e) {
	        logger.error("Excel translation error: {}", e.getMessage(), e);
	        throw e;
	    }

	    logger.info("Excel translation completed: {}", outputFile.getAbsolutePath());
	    return outputFile;
	}

	
	private String removeZeroWidth(String s) {
        if (s == null) return "";
        return s
                .replace("\u200B", "")
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace("\uFEFF", "")
                .trim();
    }
	
	// Text fallback
	public String fallback(String sourceLang, String targetLang, String text, Throwable t) {
	    logger.error("Fallback triggered for text translation {} -> {} due to {}",
	            sourceLang, targetLang, t.getMessage());
	    return String.format("""
	            TRANSLATION_TEMPORARILY_UNAVAILABLE
	                
	            Translation service is temporarily unavailable.
	            Original text: %s
	            Source: %s -> Target: %s
	                
	            Please retry after 5 minutes.
	            Error: %s
	            """, text, sourceLang, targetLang, t.getMessage());
	}

	// File fallback
	public File fallback(MultipartFile inputFile, String source, String target, Throwable t) {
	    logger.error("Fallback for FILE translation {} -> {}. Reason: {}",
	            source, target, t.getMessage());
	    File errorFile = new File("/tmp/error_" + inputFile.getOriginalFilename());
	    try (FileWriter writer = new FileWriter(errorFile)) {
	        writer.write("TRANSLATION_FAILED: " + t.getMessage() + "\n");
	        writer.write("Source: " + source + " Target: " + target + "\n");
	        writer.write("Retry after 5 minutes\n");
	    } catch (IOException e) {
	    	logger.error("Fallback file creation failed:" + e.getMessage());
		}
	    return errorFile;
	}

}
