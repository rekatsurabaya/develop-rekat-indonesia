package com.dure.imonitor.cases.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "responder_caseid_linking")
public class ResponderCaseIdLinking extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "responder_caseid_linking_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	private Long caseId;

	private Long responderId;
	
	private Long assignBy;

	public ResponderCaseIdLinking(Long id, @NotBlank @Size(max = 20) String communityId, Long caseId, Long responderId,
			Long assignBy,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.caseId = caseId;
		this.responderId = responderId;
		this.assignBy = assignBy;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public ResponderCaseIdLinking() {
		
	}
	
	
	
}
