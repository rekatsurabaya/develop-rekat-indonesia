package com.dure.imonitor.firebasedata.firebaseModel;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "firebase_community_url")
public class FirebaseUrls {
	
	@Id
	private Long id;
	private String firebaseUrl;
	private String communityId;
	private String communityName;
	

}
