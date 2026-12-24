package com.dure.imonitor.user.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCommunityListForUserResponse {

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
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdDate;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastModifiedDate;
}
