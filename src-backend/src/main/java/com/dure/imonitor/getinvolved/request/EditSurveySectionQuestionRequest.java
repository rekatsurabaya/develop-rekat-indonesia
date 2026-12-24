package com.dure.imonitor.getinvolved.request;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class EditSurveySectionQuestionRequest {

    private String communityId;
    private Long surveyId;
    private Long sectionId;
    private List<EditSurveySectionQuestionnaireRequest> surveySectionQuestionnaireList;
    
    //forMultiDependency Edit
    private Boolean parentCheck = Boolean.TRUE;
	private Long languageId;
	private Long dependentSubQuestionId;
    private Long subQuestionId;
	private Long surveySectionQuestionId;
    private Map<String,Map<Long,List<Long>>> dependentQuesMap;
    private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
}
