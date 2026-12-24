package com.dure.imonitor.getconnected.model;

import java.util.List
;
import java.util.Map;
import java.util.Set;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "reported_users")
@AllArgsConstructor
@NoArgsConstructor
public class ReportedUsers {
	
	

	@Transient
	public static final String SEQUENCE_NAME = "reported_users_sequence";
	
	@Id
	private Long id;
	
	private String communityId;
	
	private Long userId; 
	
	private Long noOfReports;
	
	private Map<String,Map<String,Set<Long>>> userReporterIdsWithMessages;
	
	private List<Long> userReporterIds;

	public ReportedUsers(Long id, String communityId, Long userId, Long noOfReports, List<Long> userReporterIds) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.userId = userId;
		this.noOfReports = noOfReports;
		this.userReporterIds = userReporterIds;
	}
	
	
	

}
