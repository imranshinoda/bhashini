package com.language.translation.util;

import org.springframework.web.multipart.MultipartFile;

import com.language.translation.exceptions.InvalidFileTypeException;
import com.language.translation.exceptions.MissingTranslationParamsException;

public class ValidationUtils {
	
	public static void validateTextFile(MultipartFile file) {
	    String originalFilename = file.getOriginalFilename();
	    if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".txt")) {
	        throw new InvalidFileTypeException(
	            "Only .txt text files are allowed. Received: " + 
	            (originalFilename != null ? originalFilename : "no filename"));
	    }
	}

	public static void validateExcelFile(MultipartFile file) {
	    String originalFilename = file.getOriginalFilename();
	    if (originalFilename == null || 
	        (!originalFilename.toLowerCase().endsWith(".xls") && 
	         !originalFilename.toLowerCase().endsWith(".xlsx"))) {
	        throw new InvalidFileTypeException(
	            "Only .xls or .xlsx Excel files are allowed. Received: " + 
	            (originalFilename != null ? originalFilename : "no filename"));
	    }
	}
	
	public static void validateTranslationParams(String sourceLang, String targetLang) {
	    if (sourceLang == null || sourceLang.trim().isEmpty() || 
	        targetLang == null || targetLang.trim().isEmpty()) {
	        throw new MissingTranslationParamsException(
	            "Missing or empty sourceLang/targetLang parameters");
	    }
	}

}
