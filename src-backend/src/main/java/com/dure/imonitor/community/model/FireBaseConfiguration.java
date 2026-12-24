package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "firebase_configuration")
@AllArgsConstructor
@NoArgsConstructor
public class FireBaseConfiguration {
	
	@Id
	private Long id;
	
	private String communityId;
	
	private String databaseURL;
	
	private Boolean isActive;

}
