package com.dure.imonitor.getinvolved.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getinvolved.dto.MasterSurveyDTO;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_survey")
public class MasterSurvey extends BaseDocument {

    @Transient
    public static final String SEQUENCE_NAME = "master_survey_sequence";
    
    @Transient
    public static final String SURVEY_ID_SEQUENCE_NAME = "survey_id_sequence";

    @Id
    @Indexed(unique = true)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Indexed
    private String communityId;
    
    @Indexed
    private Long surveyId;
    
    @Indexed
    private Long languageId;
    
    private String name;
    
    private String description;
    
    private String status;
    
    private String channelType;
    
    private Location location;
    
    private String iconUrl;
    
    private Boolean isSectionEnabled = Boolean.FALSE;
    
    private Boolean isActive = Boolean.TRUE;
    
    private Long sequenceId;
    
	private String managingStatus = "Open";
	
	private Boolean isAIspecific = Boolean.FALSE;
	
    private Boolean isImageCapture = Boolean.TRUE;
	
	private Boolean isCameraCapture = Boolean.TRUE;
	
	private Boolean isVideoCapture = Boolean.TRUE;
	
	private Boolean isAudioCapture = Boolean.TRUE;
	
	private Boolean surveyScoreFlag=Boolean.FALSE;
	
	private Long roleId;  // added for UNAIDS
	
	private String roleType;  // added for UNAIDS
	
	
	
	private Boolean specialSurvey = Boolean.FALSE;// Special Survey
	
	private List<RegistrationInfoFilter> registrationInfoFilter;
	//new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	private Long masterCategory ;
	
	private String categoryName;
	
	private List<String> categoryNameList;
	
	private Boolean enableSRVerification = Boolean.FALSE;
	
	private Boolean isVisibleforApp = Boolean.TRUE;

    public MasterSurveyDTO getMasterSurveyDTO() {
        return new MasterSurveyDTO(id, communityId, surveyId, languageId, name, description, status,
        		channelType, location, iconUrl,isSectionEnabled, isActive, sequenceId,isAIspecific, createdDate, lastModifiedDate,
        		createdBy, lastModifiedBy,surveyScoreFlag,roleId,roleType,specialSurvey,registrationInfoFilter,userRegistrationFilterData,masterCategory,categoryName,categoryNameList,enableSRVerification ,  isVisibleforApp);
    }
    
    public MasterSurvey(Long id, @NotBlank @Size(max = 20) String communityId, Long surveyId, Long languageId, String name,
    		String description, String status, String channelType, Location location, String iconUrl, Boolean isSectionEnabled,
    		Boolean isActive, Long sequenceId, String managingStatus, Boolean isAIspecific, Boolean surveyScoreFlag,Long roleId, String roleType,Boolean specialSurvey,
    		List<RegistrationInfoFilter> registrationInfoFilter,UserRegistrationQuestionOptionData userRegistrationFilterData,Long masterCategory,String categoryName,List<String> categoryNameList, Boolean enableSRVerification , Boolean isVisibleforApp) {
    	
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
    	this.managingStatus = managingStatus;
    	this.isAIspecific = isAIspecific;
    	this.surveyScoreFlag= surveyScoreFlag;
    	this.roleId=roleId;
    	this.roleType=roleType;
    	this.specialSurvey= specialSurvey;
    	this.registrationInfoFilter = registrationInfoFilter;
    	this.userRegistrationFilterData = userRegistrationFilterData;
    	this.masterCategory= masterCategory;
    	this.categoryName= categoryName;
    	this.categoryNameList= categoryNameList;
    	this.enableSRVerification= enableSRVerification;
    	this.isVisibleforApp = isVisibleforApp;
    	
    }
    
    public MasterSurvey() {
    	
    }

	

}
