package com.language.translation.DTO;

import java.util.List;

public class BhasiniRequest {
    private List<PipelineTask> pipelineTasks;
    private InputData inputData;

    public BhasiniRequest(String text, String sourceLang, String targetLang) {
        this.pipelineTasks = List.of(new PipelineTask(sourceLang, targetLang));
        this.inputData = new InputData(List.of(new InputData.Input(text)));
    }

    public List<PipelineTask> getPipelineTasks() { return pipelineTasks; }
    public InputData getInputData() { return inputData; }

    public static class PipelineTask {
        private String taskType = "translation";
        private Config config;

        public PipelineTask(String sourceLang, String targetLang) {
            this.config = new Config(sourceLang, targetLang);
        }

        public String getTaskType() { return taskType; }
        public Config getConfig() { return config; }
    }

    public static class Config {
        private Language language;
        private String serviceId;
        private String modelId;

        public Config(String sourceLang, String targetLang) {
            this.language = new Language(sourceLang, targetLang);
        }

        public Language getLanguage() { return language; }
        public String getServiceId() { return serviceId; }
        public void setServiceId(String serviceId) { this.serviceId = serviceId; }
        public String getModelId() { return modelId; }
        public void setModelId(String modelId) { this.modelId = modelId; }
    }

    public static class Language {
        private String sourceLanguage;
        private String targetLanguage;

        public Language(String sourceLanguage, String targetLanguage) {
            this.sourceLanguage = sourceLanguage;
            this.targetLanguage = targetLanguage;
        }

        public String getSourceLanguage() { return sourceLanguage; }
        public String getTargetLanguage() { return targetLanguage; }
    }

    public static class InputData {
        private List<Input> input;

        public InputData(List<Input> input) {
            this.input = input;
        }

        public List<Input> getInput() { return input; }

        public static class Input {
            private String source;

            public Input(String source) {
                this.source = source;
            }

            public String getSource() { return source; }
        }
    }
}
