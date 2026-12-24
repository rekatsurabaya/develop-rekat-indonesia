package com.dure.imonitor.rasabot.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
public class BotDatabaseDetailsDTO  {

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

	public BotDatabaseDetailsDTO(Long id, String communityId, String botType, String databaseURL, String databaseName,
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

	public BotDatabaseDetailsDTO() {
		
		// TODO Auto-generated constructor stub
	}
	
	
}
