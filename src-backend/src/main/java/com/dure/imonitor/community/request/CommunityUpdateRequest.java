package com.dure.imonitor.community.request;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.community.model.MultifactorAuthFlags;
import com.dure.imonitor.community.pojo.CommunityLanguageLinking;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class CommunityUpdateRequest {
	
	@NotEmpty(message = "CommunityId cannot be blank")
	private String id;
	
	@NotEmpty(message = "Email cannot be blank")
	private String email;

	@NotEmpty(message = "Community Name cannot be blank")
	private String name;
	
	@NotEmpty(message = "Project Name cannot be blank")
	private String project;
	
	@NotEmpty(message = "Community Type cannot be blank")
	private String communityType;
	
	private String summary;
	
	@NotEmpty(message = "Language cannot be blank")
	private List<CommunityLanguageLinking> communityLanguageLinking;
	
	@NotEmpty(message = "Map cannot be blank")
	private String defaultMapView;
	
	private String helpDeskNo;
	
	private String logo;
	
	public String communityMobileUrl;
	private String latitude;

	private String longitude;
	
	private String timezone;
	
	private String title;
	
	private String description;
	
	private String image;
	
	private ArrayList<String> tags;
	
	private Boolean schedulerFlag=Boolean.FALSE;
	
	private JSONArray locationMappedCommunity;

	private LinkedList<Map<String,String>> additionalContent;

	private String dashboardURL;
	
	private String contactEmail;
	
	private String contactNumber;
	
	private Boolean facilityDataUserRegistrationWise=Boolean.FALSE;

	private String cacheProvider;

	private Boolean enableCache = Boolean.TRUE;
	
	private Boolean authFlag;
	
	private MultifactorAuthFlags multifactorAuthFlag;
	
	private Boolean enableEscalation = Boolean.FALSE;
	
}
