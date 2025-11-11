package com.photoeditor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransformRequest {
    private List<TransformOperation> pipeline;
    private String outputFormat;
    private Integer quality;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransformOperation {
        private String op;
        private Integer x;
        private Integer y;
        private Integer w;
        private Integer h;
        private Integer width;
        private Integer height;
        private String name;
        private Double brightness;
        private Double contrast;
        private Double saturation;
        private Integer angle;
        private Boolean horizontal;
        private Boolean vertical;
    }
}

