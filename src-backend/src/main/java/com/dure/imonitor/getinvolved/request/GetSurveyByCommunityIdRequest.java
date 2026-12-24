package com.dure.imonitor.getinvolved.request;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetSurveyByCommunityIdRequest {

    @NotEmpty(message = "CommunityId cannot be blank")
    private String communityId;

   
    private Long languageId;
    
    private String type;
    
    private Long surveyId;
    
    private Boolean isSpecialSuvrey = Boolean.FALSE;
    
    //List for User in TBModel --> Childhood TB
    private List<Long> surveyList ;
    
    private String categoryName;
    
    private Long roleId;
    
    private Integer limitFrom;
    
    private Integer limitTo;
}
