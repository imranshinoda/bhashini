package com.language.translation.exceptions;

public class InvalidFileTypeException extends RuntimeException {
    
	private static final long serialVersionUID = 6781787151834844004L;

	public InvalidFileTypeException(String message) {
        super(message);
    }
}
