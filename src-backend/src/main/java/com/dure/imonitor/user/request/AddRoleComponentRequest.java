package com.dure.imonitor.user.request;

import com.dure.imonitor.user.pojo.Layouts;

import lombok.Data;

@Data
public class AddRoleComponentRequest {

	private Long parentComponentId;
	private String section;
	private String communityId;
	private String name;
	private String description;
	private String backgroundImage;
	private String path;
	private String componentType;
	private String componentStyle;
	private Boolean visible = Boolean.FALSE;
	private String icon;
	private String className;
	private String iconColor;
	private Layouts layout;
	private String playStoreLink;
	private String appStoreLink;;
	private Boolean visibleForBot = Boolean.TRUE;
}
