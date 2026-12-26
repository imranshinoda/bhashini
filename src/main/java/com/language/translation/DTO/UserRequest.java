package com.language.translation.DTO;

public class UserRequest {
	
	private String text;
    private String sourceLang;
    private String targetLang;
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public UserRequest(String text, String sourceLang, String targetLang) {
		super();
		this.text = text;
		this.sourceLang = sourceLang;
		this.targetLang = targetLang;
	}
	public String getSourceLang() {
		return sourceLang;
	}
	public void setSourceLang(String sourceLang) {
		this.sourceLang = sourceLang;
	}
	public String getTargetLang() {
		return targetLang;
	}
	public void setTargetLang(String targetLang) {
		this.targetLang = targetLang;
	}

}
