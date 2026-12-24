package com.dure.imonitor.user.pojo;

import java.util.List;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
public class ComponentVariables {

	@Transient
    public static final String SEQUENCE_NAME = "componentvariables_sequence";
	
	private Long componentId;
	private String name;
	private String description;
	private String backgroundImage;
	private String label;
	private String path;
	private String componentType;
	private String componentStyle;
	private Boolean visible;
	private String show;
	private String icon;
	private String className;
	private String iconColor;
	private Layouts layout;
	private String playStoreLink;
	private String appStoreLink;
	private Boolean isactive;
	private List<ComponentVariables> childs;
	private Boolean enableTwoFactorAuthentication = Boolean.FALSE;
	private int LoginPinResetTime;
	private Boolean visibleForBot= Boolean.FALSE;;
	private Object infographics;
	public ComponentVariables(Long componentId, String name, String label, String path, String componentType,
			String componentStyle, Boolean visible, String show, Boolean isactive,Boolean visibleForBot) {
		super();
		this.componentId = componentId;
		this.name = name;
		this.label = label;
		this.path = path;
		this.componentType = componentType;
		this.componentStyle = componentStyle;
		this.visible = visible;
		this.show = show;
		this.isactive = isactive;
		this.visibleForBot = visibleForBot;
	}
	public ComponentVariables() {}

	public ComponentVariables(Long componentId, String name, String description, String backgroundImage, String label,
			String path, String componentType, String componentStyle, Boolean visible, String icon, String className,
			String iconColor, Layouts layout,String playStoreLink,String appStoreLink, Boolean isactive,Boolean visibleForBot) {
		super();
		this.componentId = componentId;
		this.name = name;
		this.description = description;
		this.backgroundImage = backgroundImage;
		this.label = label;
		this.path = path;
		this.componentType = componentType;
		this.componentStyle = componentStyle;
		this.visible = visible;
		this.icon = icon;
		this.className = className;
		this.iconColor = iconColor;
		this.layout = layout;
		this.playStoreLink = playStoreLink;
		this.appStoreLink = appStoreLink;
		this.isactive = isactive;
		this.visibleForBot = visibleForBot;
	}
	public ComponentVariables(Long componentId, String name, String description, String backgroundImage, String label,
			String path, String componentType, String componentStyle, Boolean visible, String show, String icon,
			String className, String iconColor, Layouts layout, Boolean isactive, List<ComponentVariables> childs,
			Boolean enableTwoFactorAuthentication, int loginPinResetTime,Boolean visibleForBot) {
		super();
		this.componentId = componentId;
		this.name = name;
		this.description = description;
		this.backgroundImage = backgroundImage;
		this.label = label;
		this.path = path;
		this.componentType = componentType;
		this.componentStyle = componentStyle;
		this.visible = visible;
		this.show = show;
		this.icon = icon;
		this.className = className;
		this.iconColor = iconColor;
		this.layout = layout;
		this.isactive = isactive;
		this.childs = childs;
		this.enableTwoFactorAuthentication = enableTwoFactorAuthentication;
		LoginPinResetTime = loginPinResetTime;
		this.visibleForBot = visibleForBot;
	}
		// TODO Auto-generated method stub
		
	
}
