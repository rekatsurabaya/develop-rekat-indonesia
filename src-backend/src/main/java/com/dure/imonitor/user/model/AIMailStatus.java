package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document (collection = "ai_mailstatus")
public class AIMailStatus {
	
	@Transient
    public static final String SEQUENCE_NAME = "ai_mailstatus_sequence";
	
	@Id
	private Long id;
	
    private String to;
	
	private String from;
	
	private String cc;
	
	private String body;
	
	private String subject;
	
	private String Response;


}
