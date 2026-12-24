package com.dure.imonitor.community.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "server_configuration")
public class ServerConfiguration {
	
	@Id
	@Field("communityId")
	private String id;
	
	private String communityName;
	private String googleMapKey;
	private String apiKey;
	private String mobileGoogleKey;
	private String backendGoogleKey;
	private String authDomain;
	private String databaseURL;
	private String projectId;
	private String storageBucket;
	private String messagingSenderId;
	private String appId;
	private String measurementId;
	private String serverKey;
	
	public ServerConfiguration(String id, String communityName, String googleMapKey, String apiKey,
			String mobileGoogleKey, String backendGoogleKey, String authDomain, String databaseURL, String projectId,
			String storageBucket, String messagingSenderId, String appId, String measurementId, String serverKey) {
		this.id = id;
		this.communityName = communityName;
		this.googleMapKey = googleMapKey;
		this.apiKey = apiKey;
		this.mobileGoogleKey = mobileGoogleKey;
		this.backendGoogleKey = backendGoogleKey;
		this.authDomain = authDomain;
		this.databaseURL = databaseURL;
		this.projectId = projectId;
		this.storageBucket = storageBucket;
		this.messagingSenderId = messagingSenderId;
		this.appId = appId;
		this.measurementId = measurementId;
		this.serverKey = serverKey;
	}


}
