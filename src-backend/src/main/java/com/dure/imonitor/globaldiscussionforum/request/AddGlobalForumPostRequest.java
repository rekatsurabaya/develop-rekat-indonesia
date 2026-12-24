package com.dure.imonitor.globaldiscussionforum.request;


import java.util.List;

import lombok.Data;

@Data
public class AddGlobalForumPostRequest {
	
	private Long id;
	private Long globalForumId;
	private String communityId;
	private Long userId;
	private String userName;
	private Boolean isactive = Boolean.TRUE;
	private Long languageId;
	private String content;
	private String title;
	private List<Long> tags;
	private String avatar;
	private String country;
	private String imageVideo;
	private Boolean pushNotification=Boolean.FALSE;
	
	private String redirectURL;
	private String notificationForeground;
	private String additionalInfoId;
	private String additionalInfoType;
}
