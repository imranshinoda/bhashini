package com.language.translation.exceptions;

public class MissingTranslationParamsException extends IllegalArgumentException {
    
	private static final long serialVersionUID = 2422256893506692401L;

	public MissingTranslationParamsException(String message) {
        super(message);
    }
}
