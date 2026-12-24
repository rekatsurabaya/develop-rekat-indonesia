package com.dure.imonitor.social.dto;

import lombok.Data;

@Data
public class LLMRequest {
    private String messages;
    private double temperature = 0.1;
    private int max_tokens = 200;
    private boolean stream = false;

    private String communityId;
    private String socialUID;
    private Long userId;
    private String socialChannel;
    private String llmModel;
}
