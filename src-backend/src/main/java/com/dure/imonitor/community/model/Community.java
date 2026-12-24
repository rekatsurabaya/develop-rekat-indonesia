package com.dure.imonitor.community.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.dto.CommunityDTO;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;
@Data
@ToString
@Document(collection = "community")
public class Community extends BaseDocument {

	private static final long serialVersionUID = 1L;

	@Id
	@Indexed
	private String id;
	
	// @NotNull
	//private MasterCommunityType masterCommunityType;     
	
	@NotNull
	private String name;
	
	@Email
	private String email;
	
	private String project;
	
	@NotNull
	private String communityType;

	private String summary;
	
	@NotNull
	private List<CommunityLanguageLinking> communityLanguageLinking;
	
	private String defaultMapView;
	
	private String helpDeskNo;
	
	private String logo;
	
	@NotNull
	private String registrationMode;
	
	private String communityVersion;
	
	private String title;
	
	private String description;

	private String socialProvider;

	private String ext1;

	private String mobileAppVersion;
	
	private Boolean isactive = Boolean.TRUE;
	
	private String communityMobileUrl;
	
	private String defaultLocation;
	
	private String latitude;

	private String longitude;
	
	private String timezone;
	private String image;
	
	private ArrayList<String> tags;
	private String templateTitle;
	
	private Boolean enableTwofactorAuthentcation = Boolean.FALSE;
	private Integer loginPinResetTime;
	private String templateDescription;
	private String reportFormat = Constants.DEFAULT_REPORTFORMAT;
	private Boolean isTemplateConfigured= Boolean.FALSE;

	private Boolean isEnableResponderNotification = Boolean.FALSE;
	
	private Boolean enableAssistedModelFlag = Boolean.FALSE;
	
	private Boolean otpBySMS = Boolean.FALSE;
	
	private Boolean schedulerFlag=Boolean.FALSE;
	
	private JSONArray locationMappedCommunity;
	
	private LinkedList<Map<String,String>> additionalContent;
	
	private String dashboardURL;
	
	private String contactEmail;
	
	private String contactNumber;
	
	private Boolean facilityDataUserRegistrationWise = Boolean.FALSE;

	private String cacheProvider;

	private Boolean fromCache = Boolean.TRUE;
	
	private Boolean authFlag=Boolean.FALSE;
	
	private MultifactorAuthFlags multifactorAuthFlags;
	
	private Boolean enableEscalation = Boolean.FALSE;

	public CommunityDTO getCommunityDTO() {
		return new CommunityDTO(id, name, email, project, communityType, summary, communityLanguageLinking, defaultMapView, helpDeskNo, logo,
				registrationMode,communityVersion, communityMobileUrl, createdDate, lastModifiedDate);
	}

	public Community(String id,String name,String email,String registrationMode,String defaultMapView,String communityVersion,
			List<CommunityLanguageLinking> communityLanguageLinking) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.registrationMode = registrationMode;
		this.defaultMapView = defaultMapView;
		this.communityVersion = communityVersion;
		this.communityLanguageLinking = communityLanguageLinking;
		this.isactive = Boolean.FALSE;
	}
	
	public Community(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo,@NotNull String registrationMode,String communityVersion,Boolean isactive) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.project = project;
		this.communityType = communityType;
		this.summary = summary;
		this.communityLanguageLinking = communityLanguageLinking;
		this.defaultMapView = defaultMapView;
		this.helpDeskNo = helpDeskNo;
		this.logo = logo;
		this.registrationMode = registrationMode;
		this.communityVersion = communityVersion;
		this.isactive = isactive;
	}
	
	public Community(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo,@NotNull String registrationMode,String communityVersion,String communityMobileUrl,Boolean isactive) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.project = project;
		this.communityType = communityType;
		this.summary = summary;
		this.communityLanguageLinking = communityLanguageLinking;
		this.defaultMapView = defaultMapView;
		this.helpDeskNo = helpDeskNo;
		this.logo = logo;
		this.registrationMode = registrationMode;
		this.communityVersion = communityVersion;
		this.communityMobileUrl = communityMobileUrl;
		this.isactive = isactive;
	}
	
	public Community() {
		
	}

	public Community(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo, @NotNull String registrationMode, String communityVersion, String title, String description,
			String socialProvider, String ext1, String mobileAppVersion, Boolean isactive, String communityMobileUrl,
			String defaultLocation, String latitude, String longitude, String timezone, String image,
			ArrayList<String> tags, String templateTitle, String templateDescription, String reportFormat,
			Boolean isTemplateConfigured, Boolean isEnableResponderNotification) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.project = project;
		this.communityType = communityType;
		this.summary = summary;
		this.communityLanguageLinking = communityLanguageLinking;
		this.defaultMapView = defaultMapView;
		this.helpDeskNo = helpDeskNo;
		this.logo = logo;
		this.registrationMode = registrationMode;
		this.communityVersion = communityVersion;
		this.title = title;
		this.description = description;
		this.socialProvider = socialProvider;
		this.ext1 = ext1;
		this.mobileAppVersion = mobileAppVersion;
		this.isactive = isactive;
		this.communityMobileUrl = communityMobileUrl;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
		this.image = image;
		this.tags = tags;
		this.templateTitle = templateTitle;
		this.templateDescription = templateDescription;
		this.reportFormat = reportFormat;
		this.isTemplateConfigured = isTemplateConfigured;
		this.isEnableResponderNotification = isEnableResponderNotification;
	}

	public Community(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo, @NotNull String registrationMode, String communityVersion, String title, String description,
			String socialProvider, String ext1, String mobileAppVersion, Boolean isactive, String communityMobileUrl,
			String defaultLocation, String latitude, String longitude, String timezone, String image,
			ArrayList<String> tags, String templateTitle, Boolean enableTwofactorAuthentcation,
			Integer loginPinResetTime, String templateDescription, String reportFormat, Boolean isTemplateConfigured,
			Boolean isEnableResponderNotification, Boolean enableAssistedModelFlag, Boolean otpBySMS) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.project = project;
		this.communityType = communityType;
		this.summary = summary;
		this.communityLanguageLinking = communityLanguageLinking;
		this.defaultMapView = defaultMapView;
		this.helpDeskNo = helpDeskNo;
		this.logo = logo;
		this.registrationMode = registrationMode;
		this.communityVersion = communityVersion;
		this.title = title;
		this.description = description;
		this.socialProvider = socialProvider;
		this.ext1 = ext1;
		this.mobileAppVersion = mobileAppVersion;
		this.isactive = isactive;
		this.communityMobileUrl = communityMobileUrl;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
		this.image = image;
		this.tags = tags;
		this.templateTitle = templateTitle;
		this.enableTwofactorAuthentcation = enableTwofactorAuthentcation;
		this.loginPinResetTime = loginPinResetTime;
		this.templateDescription = templateDescription;
		this.reportFormat = reportFormat;
		this.isTemplateConfigured = isTemplateConfigured;
		this.isEnableResponderNotification = isEnableResponderNotification;
		this.enableAssistedModelFlag = enableAssistedModelFlag;
		this.otpBySMS = otpBySMS;
	}

	Community(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo, @NotNull String registrationMode, String communityVersion, String title, String description,
			String socialProvider, String ext1, String mobileAppVersion, Boolean isactive, String communityMobileUrl,
			String defaultLocation, String latitude, String longitude, String timezone, String image,
			ArrayList<String> tags, String templateTitle, Boolean enableTwofactorAuthentcation,
			Integer loginPinResetTime, String templateDescription, String reportFormat, Boolean isTemplateConfigured,
			Boolean isEnableResponderNotification, Boolean enableAssistedModelFlag, Boolean otpBySMS,LinkedList<Map<String,String>> additionalContent, String cacheProvider,Boolean enableEscalation) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.project = project;
		this.communityType = communityType;
		this.summary = summary;
		this.communityLanguageLinking = communityLanguageLinking;
		this.defaultMapView = defaultMapView;
		this.helpDeskNo = helpDeskNo;
		this.logo = logo;
		this.registrationMode = registrationMode;
		this.communityVersion = communityVersion;
		this.title = title;
		this.description = description;
		this.socialProvider = socialProvider;
		this.ext1 = ext1;
		this.mobileAppVersion = mobileAppVersion;
		this.isactive = isactive;
		this.communityMobileUrl = communityMobileUrl;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
		this.image = image;
		this.tags = tags;
		this.templateTitle = templateTitle;
		this.enableTwofactorAuthentcation = enableTwofactorAuthentcation;
		this.loginPinResetTime = loginPinResetTime;
		this.templateDescription = templateDescription;
		this.reportFormat = reportFormat;
		this.isTemplateConfigured = isTemplateConfigured;
		this.isEnableResponderNotification = isEnableResponderNotification;
		this.enableAssistedModelFlag = enableAssistedModelFlag;
		this.otpBySMS = otpBySMS;
		this.additionalContent = additionalContent;
		this.cacheProvider = cacheProvider;
		this.enableEscalation = enableEscalation;
	}

	
	

	
}
