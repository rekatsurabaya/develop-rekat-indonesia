package com.dure.imonitor.getinvolved.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetSectionByIdResponse {

    private Long id;
    private String communityId;
    private Long languageId;
    private Long surveyId;
    private String name;
    private String description;
    private Boolean sectionScoreFlag=Boolean.FALSE;
    
}
