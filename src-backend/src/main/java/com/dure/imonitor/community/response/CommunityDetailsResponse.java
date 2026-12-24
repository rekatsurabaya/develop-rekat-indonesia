package com.dure.imonitor.community.response;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.model.CommunityBranding;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class CommunityDetailsResponse {

	private String id;
	
	private String name;
	
	private String email;
	
	private String project;
	
	private String communityType;
	
	private String summary;
	
	private List<CommunityLanguageLinking> communityLanguageLinking;
	
	private String defaultMapView;     
	
	private String helpDeskNo;
	
	private String logo;
	
	private String registrationMode;   
	
	private String communityVersion;
	
	private String communityMobileUrl;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdDate;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastModifiedDate;
	private CommunityBranding communityBranding;
	private String defaultLocation;
	
	private String latitude;

	private String longitude;
	
	private String timezone;
	
	private Boolean isActive;

	private Boolean schedulerFlag=Boolean.FALSE;
	
	private JSONArray locationMappedCommunity;
	
	private List<Map<String,String>> additionalContent;

	private String cacheProvider;

	private Boolean fromCache;
	
	private Boolean enableEscalation = Boolean.FALSE;
	
	private List<String> countryLocation;
	
	public CommunityDetailsResponse(String id, String name, String email, String project, String communityType,
			String summary, List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView,
			String helpDeskNo, String logo, String registrationMode, String communityVersion, String communityMobileUrl,
			Date createdDate, Date lastModifiedDate, CommunityBranding communityBranding, String defaultLocation,
			String latitude, String longitude, String timezone) {
		super();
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
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.communityBranding = communityBranding;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
	}

	public CommunityDetailsResponse(String id, String name, String email, String project, String communityType,
			String summary, List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView,
			String helpDeskNo, String logo, String registrationMode, String communityVersion, String communityMobileUrl,
			Date createdDate, Date lastModifiedDate, CommunityBranding communityBranding, String defaultLocation,
			String latitude, String longitude, String timezone, Boolean isActive) {
		super();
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
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.communityBranding = communityBranding;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
		this.isActive = isActive;
	}

	public CommunityDetailsResponse(String id, String name, String email, String project, String communityType,
			String summary, List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView,
			String helpDeskNo, String logo, String registrationMode, String communityVersion, String communityMobileUrl,
			Date createdDate, Date lastModifiedDate, CommunityBranding communityBranding, String defaultLocation,
			String latitude, String longitude, String timezone, Boolean isActive, Boolean schedulerFlag,
			JSONArray locationMappedCommunity, List<Map<String,String>> additionalContent, String cacheProvider, Boolean fromCache,Boolean enableEscalation,List<String>countryLocation) {
		super();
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
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.communityBranding = communityBranding;
		this.defaultLocation = defaultLocation;
		this.latitude = latitude;
		this.longitude = longitude;
		this.timezone = timezone;
		this.isActive = isActive;
		this.schedulerFlag = schedulerFlag;
		this.locationMappedCommunity = locationMappedCommunity;
		this.additionalContent = additionalContent;
		this.cacheProvider = cacheProvider;
		this.fromCache = fromCache;
		this.enableEscalation = enableEscalation;
		this.countryLocation = countryLocation;
	}

	
}
