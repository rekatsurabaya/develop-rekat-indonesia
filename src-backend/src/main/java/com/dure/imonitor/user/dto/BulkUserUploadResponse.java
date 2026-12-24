package com.dure.imonitor.user.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BulkUserUploadResponse {
    private boolean success;
    private String message;
    private List<UserUploadResult> results;
    private Map<String, Integer> summary;
}
