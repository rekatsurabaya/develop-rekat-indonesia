package com.dure.imonitor.community.response;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDashboardConfigurationByCommunityIdResponse {
	
	private long id;

	private String communityId;

	private Double versionid;

	private String versionstatus;

	private String onesignalRestapi;

	private String onesignalAppid;

	private String cloudinaryCloudName;

	private String cloudinaryPreset;

	private String mixpanelToken;

	private String mixpanelApiKey;

	private String mixpanelApiSecret;

	private String piwigoUrl;

	private String piwigoUserName;

	private String piwigoUserPwd;

	private String onesignalExplorerAppid;

	private String onesignalExplorerRestapi;

	private Boolean isactive;
	
	private String facebookLink;

	private String twitterLink;

	private String playStoreLink;

	private String appStoreLink;
	
	private Boolean isHybridModel = Boolean.FALSE;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdDate;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date lastModifiedDate;
	
	private Integer imageSize;

	private Integer videoSize;

	public GetDashboardConfigurationByCommunityIdResponse(long id, String communityId, Double versionid,
			String versionstatus, String onesignalRestapi, String onesignalAppid, String cloudinaryCloudName,
			String cloudinaryPreset, String mixpanelToken, String mixpanelApiKey, String mixpanelApiSecret,
			String piwigoUrl, String piwigoUserName, String piwigoUserPwd, String onesignalExplorerAppid,
			String onesignalExplorerRestapi,Boolean isHybridModel, Boolean isactive, Date createdDate, Date lastModifiedDate, Integer imageSize, Integer videoSize) {
		this.id = id;
		this.communityId = communityId;
		this.versionid = versionid;
		this.versionstatus = versionstatus;
		this.onesignalRestapi = onesignalRestapi;
		this.onesignalAppid = onesignalAppid;
		this.cloudinaryCloudName = cloudinaryCloudName;
		this.cloudinaryPreset = cloudinaryPreset;
		this.mixpanelToken = mixpanelToken;
		this.mixpanelApiKey = mixpanelApiKey;
		this.mixpanelApiSecret = mixpanelApiSecret;
		this.piwigoUrl = piwigoUrl;
		this.piwigoUserName = piwigoUserName;
		this.piwigoUserPwd = piwigoUserPwd;
		this.onesignalExplorerAppid = onesignalExplorerAppid;
		this.onesignalExplorerRestapi = onesignalExplorerRestapi;
		this.isHybridModel = isHybridModel;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.imageSize=imageSize;
		this.videoSize=videoSize;
	}

	public GetDashboardConfigurationByCommunityIdResponse() {

	}
	
}
