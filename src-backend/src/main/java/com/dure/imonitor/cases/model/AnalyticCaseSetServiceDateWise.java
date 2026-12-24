package com.dure.imonitor.cases.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.AnalyticCaseSetServiceDateWiseDTO;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "analytic_caseset_service_datewise")
public class AnalyticCaseSetServiceDateWise extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "analytic_caseset_service_datewise_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@Indexed
	private Long languageId;

	@Indexed
	private Integer caseStatusId;

	private String caseStatus;
	
	private Long totalCount;
	
	public AnalyticCaseSetServiceDateWiseDTO getAnalyticCaseSetServiceDateWiseDTO() {

		return new AnalyticCaseSetServiceDateWiseDTO(id, communityId, languageId,caseStatusId, caseStatus, totalCount, createdDate,
				lastModifiedDate, createdBy, lastModifiedBy);

	}

	public AnalyticCaseSetServiceDateWise(Long id, @NotBlank @Size(max = 20) String communityId, Long languageId,
			Integer caseStatusId, String caseStatus, Long totalCount,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.totalCount = totalCount;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public AnalyticCaseSetServiceDateWise(Long id, @NotBlank @Size(max = 20) String communityId, Long languageId,
			Integer caseStatusId, String caseStatus, Long totalCount) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.totalCount = totalCount;
	}

	public AnalyticCaseSetServiceDateWise() {
		
	}
	
	

}
