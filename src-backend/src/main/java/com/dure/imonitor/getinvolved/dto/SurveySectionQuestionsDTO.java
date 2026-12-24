package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class SurveySectionQuestionsDTO extends BaseDTO {

    private Long id;
    private String communityId;
    private Long surveySectionQuestionId;
    private Long languageId;
    private Long surveyId;
    private Long sectionId;
    private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String, Boolean> hiddenOptions;
	private Map<String,Integer> optionWeightageMap; //recently added 
	private Boolean isMandatory;
	private Boolean isActive;
	private Long sequenceId;
	private String questionIndicator;
	private String commonIdentifier;
	private List<String> imageTags;
	private Set<String> terminateQues;
	private Boolean terminateQuesFlag=Boolean.FALSE;
	private Map<String,Map<Long,List<Long>>> dependentQuesMap;
	private Map<String,Map<Long,List<String>>> multipleSectionDependentKeys;
	private String questionIdentifier;
	private String chartTitle;
	private Boolean isVisibleforApp = Boolean.TRUE;

    public SurveySectionQuestionsDTO(Long id, String communityId, Long surveySectionQuestionId,
    		Long languageId, Long surveyId, Long sectionId, String title, String description,
    		String question, String type,Map<String, String> optionMap, Map<String , Boolean> hiddenOptions ,Map<String,Integer> optionWeightageMap, Boolean isMandatory,
    		Boolean isActive,Long sequenceId, Date createdDate, Date lastModifiedDate,
    		String createdBy, String lastModifiedBy, String questionIndicator,String commonIdentifier,List<String> imageTags,Set<String> terminateQues, Boolean terminateQuesFla,Map<String,Map<Long,List<Long>>> dependentQuesMap,
    		Map<String,Map<Long,List<String>>> multipleSectionDependentKeys, String questionIdentifier, String chartTitle , Boolean isVisibleforApp) {
        this.id = id;
        this.communityId = communityId;
        this.surveySectionQuestionId = surveySectionQuestionId;
        this.languageId = languageId;
        this.surveyId = surveyId;
        this.sectionId = sectionId;
        this.title = title;
        this.description = description;
        this.question = question;
        this.type = type;
        this.optionMap = optionMap;
        this.hiddenOptions = hiddenOptions;
        this.optionWeightageMap=optionWeightageMap;
        this.isMandatory = isMandatory;
        this.isActive = isActive;
        this.sequenceId = sequenceId;
        this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.questionIndicator=questionIndicator;
        this.commonIdentifier = commonIdentifier;
        this.imageTags=imageTags;
        this.terminateQues=terminateQues;
        this.terminateQuesFlag=terminateQuesFla;
        this.dependentQuesMap=dependentQuesMap;
        this.multipleSectionDependentKeys= multipleSectionDependentKeys;
        this.questionIdentifier= questionIdentifier;
        this.chartTitle = chartTitle;
        this.isVisibleforApp = Boolean.TRUE;
    }	
    public SurveySectionQuestionsDTO() {
		
	}
}
