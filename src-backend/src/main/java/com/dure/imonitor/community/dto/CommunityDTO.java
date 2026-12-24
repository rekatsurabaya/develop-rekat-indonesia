package com.dure.imonitor.community.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.community.model.CommunityBranding;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommunityDTO extends BaseDTO{

	private String id;
	
	//private MasterCommunityType masterCommunityType;   changes done by rahul
	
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
	
	private String defaultMapView;     //changes done by rahul
	
	private String helpDeskNo;
	
	private String logo;
	
	private String registrationMode;   //changes done by rahul
	
	private String communityVersion = Constants.DEFAULT_COMMUNITY_VERSION;
	
	
	private String title;
	
	private String description;
	
	private String socialProvider;
	
	private String ext1;
	
	private String mobileAppVersion;
	
	private CommunityBranding communityBranding;
	
	private Boolean isactive = Boolean.TRUE;
	
	private String communityMobileUrl;
	
	private String latitude;

	private String longitude;
	
	private String timezone;
	
	public CommunityDTO() {
		super();
	}



	public CommunityDTO(String id, @NotNull String name, @Email String email, String project,
			@NotNull String communityType, String summary,
			@NotNull List<CommunityLanguageLinking> communityLanguageLinking, String defaultMapView, String helpDeskNo,
			String logo, String registrationMode, String communityVersion,String communityMobileUrl, Date createdDate, Date lastModifiedDate) {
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
        this.isactive = Boolean.TRUE;
	}
	
	
	
	
}
