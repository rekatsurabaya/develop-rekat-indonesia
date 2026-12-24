package com.dure.imonitor.getinvolved.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSectionBySurveyIdResponse {

    private Long id;
    private String communityId;
    private Long surveyId;
    private String name;
    private String description;
    private Boolean isActive;
    Boolean sectionScoreFlag=Boolean.FALSE;
}
