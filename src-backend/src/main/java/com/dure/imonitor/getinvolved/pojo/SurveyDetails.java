package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SurveyDetails {

    private Long languageId;
    private String name;
    private String description;
    private String status;
    private String channelType;
	private Location location;
	private String iconUrl;
	private Boolean isSectionEnabled;
	private Boolean surveyScoreFlag=Boolean.FALSE;
	private Boolean isAIspecific = Boolean.FALSE;
	private Boolean specialSurvey = Boolean.FALSE;
	private Long roleId;
	private String roleType;
	private Long masterCategory;//ID
	private String categoryName;// Name
	private List<String> categoryNameList;// List of Category
	private Boolean enableSRVerification = Boolean.FALSE;
	private Boolean isVisibleforApp  = Boolean.TRUE;
	
}