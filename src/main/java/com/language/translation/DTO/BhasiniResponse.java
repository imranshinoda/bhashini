package com.language.translation.DTO;

import java.util.List;

public class BhasiniResponse {
    private List<PipelineResponse> pipelineResponse;

    public List<PipelineResponse> getPipelineResponse() { return pipelineResponse; }

    public static class PipelineResponse {
        private String taskType;
        private List<Output> output;

        public String gettaskType() { return taskType; }
        public List<Output> getOutput() { return output; }

        public static class Output {
            private String source;
            private String target;

            public String getSource() { return source; }
            public String getTarget() { return target; }
        }
    }
}
