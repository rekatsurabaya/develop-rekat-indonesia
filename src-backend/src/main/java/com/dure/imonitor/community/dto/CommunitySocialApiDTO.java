package com.dure.imonitor.community.dto;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class CommunitySocialApiDTO {

	private Long id;
	private String communityId;
	private Double versionid = Constants.DEFAULT_VERSION_ID;
	private String versionstatus = Constants.DEFAULT_VERSTION_STATUS;
	private String onesignalRestapi = Constants.DEFAULT_ONESIGNAL_RESTAPI;
	private String onesignalAppid = Constants.DEFAULT_ONESIGNAL_APPID;
	private String cloudinaryCloudName = Constants.DEFAULT_CLOUDINARY_NAME;
	private String cloudinaryPreset = Constants.DEFAULT_CLOUDINARY_PRESET;
	private String featuredImage;
	private String mixpanelToken = Constants.DEFAULT_MIXPANEL_TOKEN;
	private String mixpanelApiKey = Constants.DEFAULT_MIXPANEL_APIKEY;
	private String mixpanelApiSecret = Constants.DEFAULT_MIXPANEL_APISECRET;
	private String piwigoUrl = Constants.DEFAULT_PIWIGOURL;
	private String piwigoUserName = Constants.DEFAULT_PIWIGO_USERNAME;
	private String piwigoUserPwd = Constants.DEFAULT_PIWIGO_PASSWORD;
	private String onesignalExplorerAppid = Constants.DEFAULT_ONESIGNAL_EXPLORE_APPID;
	private String onesignalExplorerRestapi = Constants.DEFAULT_ONESIGNAL_EXPLORE_RESTAPI;
	private String facebookLink;
	private String twitterLink;
	private String playStoreLink;
	private String appStoreLink;
	private String appVersion;
	private List<String> versionHistory;
	private Boolean isactive;
	
	

}
