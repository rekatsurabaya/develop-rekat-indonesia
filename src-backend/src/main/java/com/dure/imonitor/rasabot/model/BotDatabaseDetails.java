package com.dure.imonitor.rasabot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "bot_databasedetails")
public class BotDatabaseDetails {

	@Transient
    public static final String SEQUENCE_NAME = "botdatabasedetails_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;
	
	private String botType;
	
	private String databaseURL;
	
	private String databaseName;
	
	private String collectionName;
	
	private Boolean isactive = Boolean.TRUE;

	public BotDatabaseDetails(Long id, String communityId, String botType, String databaseURL, String databaseName,
			String collectionName, Boolean isactive) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.botType = botType;
		this.databaseURL = databaseURL;
		this.databaseName = databaseName;
		this.collectionName = collectionName;
		this.isactive = isactive;
	}

	public BotDatabaseDetails() {
		
		// TODO Auto-generated constructor stub
	}
	
	
}
