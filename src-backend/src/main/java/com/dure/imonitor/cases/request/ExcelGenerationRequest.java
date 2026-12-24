package com.dure.imonitor.cases.request;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class ExcelGenerationRequest {
    @NotNull(message = "CommunityId cannot be blank")
    private String communityId;

    @NotNull(message = "LanguageId cannot be blank")
    private Long languageId;

    //@NotNull(message = "ServiceId cannot be blank")
    private Long serviceId;

    private Long surveyId;
    
    private List<Long> sectionIds;
}
