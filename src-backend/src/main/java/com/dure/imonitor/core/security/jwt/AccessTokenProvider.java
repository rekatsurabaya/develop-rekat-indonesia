package com.dure.imonitor.core.security.jwt;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import com.dure.imonitor.core.security.controller.AddUpdateFCMCredsRequest;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.auth.oauth2.GoogleCredentials;

@Component
public class AccessTokenProvider {
	
	@Autowired
	MongoTemplate mongoTemplate;
	
	private static final List<String> SCOPES = Arrays.asList("https://www.googleapis.com/auth/cloud-platform","https://www.googleapis.com/auth/firebase.messaging");
	
	public  String getAccessToken(String communityId) throws IOException {
		
		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(communityId));
		query.fields().exclude("id").exclude("communityId");
		FCMCredentials fcmCredentials = mongoTemplate.findOne(query,FCMCredentials.class);
		
		if (fcmCredentials == null) {
            throw new IllegalArgumentException("FCM credentials not found for communityId: " + communityId);
        }
		
		String credentialsJson = convertFCMCredentialsToJson(fcmCredentials);    
		ByteArrayInputStream credentialsStream = new ByteArrayInputStream(credentialsJson.getBytes());

		try {
            GoogleCredentials googleCredentials = GoogleCredentials
                    .fromStream(credentialsStream)
                    .createScoped(SCOPES);

            googleCredentials.refresh();
            return googleCredentials.getAccessToken().getTokenValue();
        } catch (IOException e) {
            throw new IOException("Error retrieving access token from Google Credentials", e);
        }

	       
	    }
	private String convertFCMCredentialsToJson(FCMCredentials fcm) {
        
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.writeValueAsString(fcm);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting FCM object to JSON", e);
        }
    }

	
	// get FCM based on CommunnityId
	public FCMCredentials getFCMCreds(String communityId) throws IOException {

		Query query = new Query();
		query.addCriteria(Criteria.where("communityId").is(communityId));
		return mongoTemplate.findOne(query, FCMCredentials.class);
	} 
	
	
	//add - update FCM based on CommunnityId
	public String addUpdateFCMCreds(AddUpdateFCMCredsRequest addUpdateFCMCredsRequest) throws IOException {

		if(addUpdateFCMCredsRequest.getId()!=null)
		{
			Query query = new Query();
			query.addCriteria(Criteria.where("_id").is(addUpdateFCMCredsRequest.getId()));
			FCMCredentials creds = mongoTemplate.findOne(query, FCMCredentials.class);
			
			if(addUpdateFCMCredsRequest.getType()!=null)
				creds.setType(addUpdateFCMCredsRequest.getType());
			if(addUpdateFCMCredsRequest.getProjectId()!=null)
				creds.setProject_id(addUpdateFCMCredsRequest.getProjectId());
			if(addUpdateFCMCredsRequest.getPrivateKeyId()!=null) 
				creds.setPrivate_key_id(addUpdateFCMCredsRequest.getPrivateKeyId());
			if(addUpdateFCMCredsRequest.getPrivateKey()!=null)
				creds.setPrivate_key(addUpdateFCMCredsRequest.getPrivateKey());
			if(addUpdateFCMCredsRequest.getClientEmail()!=null)
				creds.setClient_email(addUpdateFCMCredsRequest.getClientEmail());
			if(addUpdateFCMCredsRequest.getClientId()!=null)
				creds.setClient_id(addUpdateFCMCredsRequest.getClientId());
			if(addUpdateFCMCredsRequest.getAuthUri()!=null) 
				creds.setAuth_uri(addUpdateFCMCredsRequest.getAuthUri());
			if(addUpdateFCMCredsRequest.getTokenUri()!=null)
				creds.setToken_uri(addUpdateFCMCredsRequest.getTokenUri());
			if(addUpdateFCMCredsRequest.getAuthProviderX5CertUrl()!=null)
				creds.setAuth_provider_x509_cert_url(addUpdateFCMCredsRequest.getAuthProviderX5CertUrl());
			if(addUpdateFCMCredsRequest.getClientX509CertUrl()!=null)
				creds.setClient_x509_cert_url(addUpdateFCMCredsRequest.getClientX509CertUrl());
			if(addUpdateFCMCredsRequest.getUniverseDomain()!=null)
				creds.setUniverse_domain(addUpdateFCMCredsRequest.getUniverseDomain());
			
			mongoTemplate.save(creds);
			return "Updated Successfully";
		}
		else
		{
			Query query = new Query();
			query.addCriteria(Criteria.where("communityId").is(addUpdateFCMCredsRequest.getCommunityId()));
			if(mongoTemplate.exists(query,FCMCredentials.class))
			{
				return "Can't Add record already exist for given community";
			}
			FCMCredentials creds = new FCMCredentials(SequenceGenerator.generateSequence(FCMCredentials.SEQUENCE_NAME),
					addUpdateFCMCredsRequest.getCommunityId(), addUpdateFCMCredsRequest.getType()
					, addUpdateFCMCredsRequest.getProjectId(), addUpdateFCMCredsRequest.getPrivateKeyId(), addUpdateFCMCredsRequest.getPrivateKey()
					, addUpdateFCMCredsRequest.getClientEmail(),addUpdateFCMCredsRequest.getClientId(), addUpdateFCMCredsRequest.getAuthUri(), 
					addUpdateFCMCredsRequest.getTokenUri(),addUpdateFCMCredsRequest.getAuthProviderX5CertUrl(),
					addUpdateFCMCredsRequest.getClientX509CertUrl(), addUpdateFCMCredsRequest.getUniverseDomain());
			mongoTemplate.save(creds);
			return "Added Successfully";
		}
		
		
	} 

}
