package com.language.translation.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Component
public class ConfigFileReader {
	
	@Value("${config_file}")
    String CONFIG_FILE;

    public String getLineSeparator() {
        return readJson().path("LINE_SEPARATOR").asText(" | ");
    }

    public List<String> getPipelineIds() {
        List<String> list = new ArrayList<>();
        readJson().path("PIPELINE_IDS").forEach(node -> list.add(node.asText()));
        return list;
    }

    public String getPipelineUrl() {
        return readJson().path("PIPELINE_URL").asText();
    }

    private JsonNode readJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(new File(CONFIG_FILE));
        } catch (Exception e) {
            throw new RuntimeException("Error reading bhasini-config.json: " + e.getMessage());
        }
    }
}
