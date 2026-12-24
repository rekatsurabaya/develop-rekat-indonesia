package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_socialDetails")
public class CommunitySocialApi extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "communitysocial_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	private String communityId;
	private Double versionid;
	private String versionstatus;
	private String onesignalRestapi;
	private String onesignalAppid;
	private String cloudinaryCloudName;
	private String cloudinaryPreset;
	private String featuredImage;
	private String mixpanelToken;
	private String mixpanelApiKey;
	private String mixpanelApiSecret;
	private String piwigoUrl;
	private String piwigoUserName;
	private String piwigoUserPwd;
	private String onesignalExplorerAppid;
	private String onesignalExplorerRestapi;
	private String facebookLink;
	private String twitterLink;
	private String playStoreLink;
	private String appStoreLink;
	private String appVersion;
	private List<String> versionHistory;
	private Boolean isactive = Boolean.TRUE;

	public CommunitySocialApi(Long id, String communityId, Double versionid, String versionstatus,
			String onesignalRestapi, String onesignalAppid, String cloudinaryCloudName, String cloudinaryPreset,
			String mixpanelToken, String mixpanelApiKey, String mixpanelApiSecret, String piwigoUrl,
			String piwigoUserName, String piwigoUserPwd, String onesignalExplorerAppid,
			String onesignalExplorerRestapi) {
	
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
	}

	public CommunitySocialApi(Long id, String communityId, Double versionid, String versionstatus,
			String onesignalRestapi, String onesignalAppid, String cloudinaryCloudName, String cloudinaryPreset,
			String mixpanelToken, String mixpanelApiKey, String mixpanelApiSecret, String piwigoUrl,
			String piwigoUserName, String piwigoUserPwd, String onesignalExplorerAppid, String onesignalExplorerRestapi,
			String facebookLink, String twitterLink, String playStoreLink, String appStoreLink,String appVersion,List<String> versionHistory) {
		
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
		this.facebookLink = facebookLink;
		this.twitterLink = twitterLink;
		this.playStoreLink = playStoreLink;
		this.appStoreLink = appStoreLink;
		this.appVersion = appVersion;
		this.versionHistory = versionHistory;
	}
	
	public CommunitySocialApi() {
		
	}

	
}
