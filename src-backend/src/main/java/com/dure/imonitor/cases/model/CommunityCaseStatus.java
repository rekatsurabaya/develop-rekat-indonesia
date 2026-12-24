package com.dure.imonitor.cases.model;

import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.master.model.MasterCaseStatus;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "community_caseStatus")
@AllArgsConstructor
@NoArgsConstructor
public class CommunityCaseStatus {
	
	@Transient
    public static final String SEQUENCE_NAME = "communityCaseStatus_sequence";
	
	@Id
	@Indexed
	private Long id;
	
	private String communityId;
	
	private List<MasterCaseStatus> caseStatus;
	
	private Boolean caseStatusFeedback;
	
	private Boolean isactive;

}
