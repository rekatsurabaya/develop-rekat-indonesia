package com.dure.imonitor.user.request;

import com.dure.imonitor.user.pojo.Layouts;

import lombok.Data;

@Data
public class UpdateComponentRequest {

	private Long componentId;
	private Long parentComponentId;
	private String section;
	private String communityId;
	private String name;
	private String description;
	private String backgroundImage;
	private Boolean visible;
	private String icon;
	private String className;
	private String iconColor;
	private Layouts layout;
	private Boolean enableTwoFactorAuthentication = Boolean.FALSE;
	private int loginPinResetTime;
	private Boolean authenticationBySMS = Boolean.FALSE;
	private String playStoreLink;
	private String appStoreLink;
	private Boolean visibleForBot = Boolean.TRUE;
	private Object infographics;
}
