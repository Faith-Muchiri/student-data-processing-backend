package com.dataprocessing.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerationRequest {
    
    @NotNull(message = "Number of records is required")
    @Min(value = 1, message = "Number of records must be at least 1")
    private Integer numberOfRecords;
}