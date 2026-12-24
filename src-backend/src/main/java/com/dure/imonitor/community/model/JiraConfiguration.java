package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "jira_configuration")
@AllArgsConstructor
@NoArgsConstructor
public class JiraConfiguration {
	
	@Transient
    public static final String SEQUENCE_NAME = "jira_configuration_sequence";
	
	@Id
	private Long id;
	
	private String communityId;
	
	private String Username;
	
	private String ApiKey;
	
	private String projectKey;
	
	private Long priorityId;
	
	private Long issueId;
	
	private Boolean isJiraFeedback = Boolean.FALSE;

}
