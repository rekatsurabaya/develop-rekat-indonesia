package com.dure.imonitor.getinvolved.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class MasterSurveyDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long surveyId;
	private Long languageId;
	private String name;
	private String description;
	private String status;
	private String channelType;
	private Location location;
	private String iconUrl;
    private Boolean isSectionEnabled;
    private Boolean isActive;
    private Long sequenceId;
    private Boolean isAIspecific = Boolean.FALSE;
    private Boolean surveyScoreFlag=Boolean.FALSE;
	private Long roleId;  // added for UNAIDS
	private String roleType; // added for UNAIDS

	private Boolean specialSurvey = Boolean.FALSE;// Special Survey

	private List<RegistrationInfoFilter> registrationInfoFilter;
	// new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;

	private Long masterCategory;
	private String categoryName;
	
	private List<String> categoryNameList;
	
	private Boolean enableSRVerification;
	private Boolean isVisibleforApp = Boolean.TRUE;
	
	public MasterSurveyDTO(Long id, String communityId,  Long surveyId, Long languageId, String name, String description, String status,
			String channelType, Location location, String iconUrl, Boolean isSectionEnabled, Boolean isActive, Long sequenceId,Boolean isAIspecific, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy,Boolean surveyScoreFlag,Long roleId,String roleType, Boolean specialSurvey,
			List<RegistrationInfoFilter> registrationInfoFilter, UserRegistrationQuestionOptionData userRegistrationFilterData, Long masterCategory , String categoryName,List<String> categoryNameList,Boolean enableSRVerification ,  Boolean isVisibleforApp) {
		this.id = id;
		this.communityId = communityId;
		this.surveyId = surveyId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.status = status;
		this.channelType = channelType;
		this.location = location;
		this.iconUrl = iconUrl;
		this.isSectionEnabled = isSectionEnabled;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.isAIspecific = isAIspecific;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.surveyScoreFlag=surveyScoreFlag;	
		this.roleId=roleId;
		this.roleType=roleType;
		
		this.specialSurvey=specialSurvey;
		this.registrationInfoFilter=registrationInfoFilter;
		this.userRegistrationFilterData=userRegistrationFilterData;
		this.masterCategory=masterCategory;
		this.categoryName = categoryName;
		this.categoryNameList = categoryNameList;
		this.enableSRVerification = enableSRVerification;
		this.isVisibleforApp = isVisibleforApp;
	}
}
