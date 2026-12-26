package com.language.translation.DTO;

import java.util.List;

public class BhasiniPipelineResponse {
    private List<PipelineResponseConfig> pipelineResponseConfig;
    private PipelineInferenceAPIEndPoint pipelineInferenceAPIEndPoint;

    public List<PipelineResponseConfig> getPipelineResponseConfig() { return pipelineResponseConfig; }
    public PipelineInferenceAPIEndPoint getPipelineInferenceAPIEndPoint() { return pipelineInferenceAPIEndPoint; }

    public static class PipelineResponseConfig {
        private String taskType;
        private List<Config> config;

        public List<Config> getConfig() { return config; }
        public String gettaskType() { return taskType; }
    }

    public static class Config {
        private String serviceId;
        private String modelId;

        public String getServiceId() { return serviceId; }
        public String getModelId() { return modelId; }
    }

    public static class PipelineInferenceAPIEndPoint {
        private String callbackUrl;
        private InferenceApiKey inferenceApiKey;

        public String getCallbackUrl() { return callbackUrl; }
        public InferenceApiKey getInferenceApiKey() { return inferenceApiKey; }
    }

    public static class InferenceApiKey {
        private String name;
        private String value;

        public String getName() { return name; }
        public String getValue() { return value; }
    }
}
