package com.dataprocessing.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcessingResponse {
    private String message;
    private String fileName;
    private Integer recordsProcessed;
}