package com.dataprocessing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerationResponse {
    private String message;
    private String fileName;
    private Integer recordsGenerated;
}