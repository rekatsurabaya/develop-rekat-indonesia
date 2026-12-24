package com.dure.imonitor.rasabot.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterSurveyDetailsResponse {

    private Long surveyId;
    
    private Long languageId;
    
    private String name;
    
    private String description;
    
    private String iconUrl;
    
    private Long sequenceId;

}
