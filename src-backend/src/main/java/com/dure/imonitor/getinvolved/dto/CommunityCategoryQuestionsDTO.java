package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.Map;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CommunityCategoryQuestionsDTO extends BaseDTO {
	
	private Long id;
    private String communityId;
    private Long questionId;
    private Long languageId;
    private String title;
	private String description;
	private String questionName;
	private String questionType;
	private String questionCategory;
	private String subType;
	private Map<Integer, String> optionMap;
	private Map<Integer , Boolean> hiddenOptions;
	private Map<Integer, String> colorMap;
	private Boolean isActive;
	private Long sequenceId;
	private Boolean isVisibleforApp = Boolean.TRUE;

    public CommunityCategoryQuestionsDTO(Long id, String communityId, Long questionId,
    		Long languageId, String title, String description,
    		String questionName, String questionType, String questionCategory, String subType, Map<Integer, String> optionMap, Map<Integer , Boolean> hiddenOptions, Map<Integer, String> colorMap,
    		Boolean isActive,Long sequenceId, Date createdDate, Date lastModifiedDate,
    		String createdBy, String lastModifiedBy, Boolean isVisibleforApp) {
        this.id = id;
        this.communityId = communityId;
        this.questionId = questionId;
        this.languageId = languageId;
        this.title = title;
        this.description = description;
        this.questionName = questionName;
        this.questionType = questionType;
        this.questionCategory = questionCategory;
        this.subType = subType;
        this.optionMap = optionMap;
        this.hiddenOptions = hiddenOptions;
        this.colorMap = colorMap;
        this.isActive = isActive;
        this.sequenceId = sequenceId;
        this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.isVisibleforApp = isVisibleforApp;
    }
    
  
}
