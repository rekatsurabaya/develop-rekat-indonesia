package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class ServiceQuestionsDTO extends BaseDTO {

    private Long id;
    private String communityId;
    private Long serviceId;
    private Long serviceQuestionId;
    private Long languageId;
    private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Map<String , Boolean> hiddenOptions;
	private Map<String, String> optionLabelMap;
	private Boolean isMandatory;
	private Boolean isActive;
	private Long sequenceId;
	private JSONArray dependentQuestions;
	private JSONArray dependentOptions;
	private Long sectionId;
	private String commonIdentifier;
	private List<String> imageTags;
	private List<String>audioURL;
	private String chartTitle;
	private String iconUrlMobile;
	private String colourCode;
	private Boolean isVisibleforApp =Boolean.TRUE;

	
    public ServiceQuestionsDTO(Long id, String communityId, Long serviceId, Long serviceQuestionId, Long languageId, 
    							String title, String description, String question, String type,
    							Map<String, String> optionMap, Boolean isMandatory, Boolean isActive,
    							Long sequenceId,JSONArray dependentQuestions,JSONArray dependentOptions,Long sectionId,String commonIdentifier, Date createdDate,Date lastModifiedDate,
    							String createdBy, String lastModifiedBy,List<String> imageTags,List<String> audioURL, String chartTitle,String iconUrlMobile,String colourCode) {
        this.id = id;
        this.communityId = communityId;
        this.serviceId = serviceId;
        this.serviceQuestionId = serviceQuestionId;
        this.languageId = languageId;
        this.title = title;
        this.description = description;
        this.question = question;
        this.type = type;
        this.optionMap = optionMap;
        this.isMandatory = isMandatory;
        this.isActive = isActive;
        this.sequenceId = sequenceId;
        this.dependentQuestions = dependentQuestions;
        this.dependentOptions = dependentOptions;
        this.sectionId = sectionId;
        this.commonIdentifier = commonIdentifier;
        this.createdDate = createdDate;
        this.lastModifiedDate = lastModifiedDate;
        this.createdBy = createdBy;
        this.lastModifiedBy = lastModifiedBy;
        this.imageTags=imageTags;
        this.audioURL = audioURL;
        this.chartTitle= chartTitle;
        this.iconUrlMobile =iconUrlMobile;
        this.colourCode=colourCode;
    }
    
	    public ServiceQuestionsDTO(Long id, String communityId, Long serviceId, Long serviceQuestionId, Long languageId, 
				String title, String description, String question, String type,
				Map<String, String> optionMap,Map<String, String> optionLabelMap, Boolean isMandatory, Boolean isActive,
				Long sequenceId,JSONArray dependentQuestions,JSONArray dependentOptions,Long sectionId,String commonIdentifier, Date createdDate,Date lastModifiedDate,
				String createdBy, String lastModifiedBy,List<String> imageTags, List<String> audioURL, String chartTitle,String iconUrlMobile,String colourCode) {
	this.id = id;
	this.communityId = communityId;
	this.serviceId = serviceId;
	this.serviceQuestionId = serviceQuestionId;
	this.languageId = languageId;
	this.title = title;
	this.description = description;
	this.question = question;
	this.type = type;
	this.optionMap = optionMap;
	this.optionLabelMap = optionLabelMap;
	this.isMandatory = isMandatory;
	this.isActive = isActive;
	this.sequenceId = sequenceId;
	this.dependentQuestions = dependentQuestions;
	this.dependentOptions = dependentOptions;
	this.sectionId = sectionId;
	this.commonIdentifier = commonIdentifier;
	this.createdDate = createdDate;
	this.lastModifiedDate = lastModifiedDate;
	this.createdBy = createdBy;
	this.lastModifiedBy = lastModifiedBy;
    this.imageTags=imageTags;
    this.audioURL = audioURL;
    this.chartTitle= chartTitle;
    this.iconUrlMobile =iconUrlMobile;
    this.colourCode=colourCode;
	}
	    
	    public ServiceQuestionsDTO(Long id, String communityId, Long serviceId, Long serviceQuestionId, Long languageId, 
				String title, String description, String question, String type,
				Map<String, String> optionMap, Map<String , Boolean> hiddenOptions ,Map<String, String> optionLabelMap, Boolean isMandatory, Boolean isActive,
				Long sequenceId,JSONArray dependentQuestions,JSONArray dependentOptions,Long sectionId,String commonIdentifier, Date createdDate,Date lastModifiedDate,
				String createdBy, String lastModifiedBy,List<String> imageTags, List<String> audioURL, String chartTitle,String iconUrlMobile,String colourCode , Boolean isVisibleforApp) {
	this.id = id;
	this.communityId = communityId;
	this.serviceId = serviceId;
	this.serviceQuestionId = serviceQuestionId;
	this.languageId = languageId;
	this.title = title;
	this.description = description;
	this.question = question;
	this.type = type;
	this.optionMap = optionMap;
	this.hiddenOptions = hiddenOptions;
	this.optionLabelMap = optionLabelMap;
	this.isMandatory = isMandatory;
	this.isActive = isActive;
	this.sequenceId = sequenceId;
	this.dependentQuestions = dependentQuestions;
	this.dependentOptions = dependentOptions;
	this.sectionId = sectionId;
	this.commonIdentifier = commonIdentifier;
	this.createdDate = createdDate;
	this.lastModifiedDate = lastModifiedDate;
	this.createdBy = createdBy;
	this.lastModifiedBy = lastModifiedBy;
    this.imageTags=imageTags;
    this.audioURL = audioURL;
    this.chartTitle= chartTitle;
    this.iconUrlMobile =iconUrlMobile;
    this.colourCode=colourCode;
    this.isVisibleforApp = isVisibleforApp;
    
	}
	    
	    
	    

	 
}
