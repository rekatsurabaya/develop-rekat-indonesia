package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.AnalyticCaseSetServiceDTO;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "analytic_caseset_service")
public class AnalyticCaseSetService extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "analytic_caseset_service_sequence";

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
	private Long serviceId;

	private String serviceName;

	@Indexed
	private Integer caseStatusId;

	private String caseStatus;
	
	private Long count;

	private Long totalCount;
	
	private Boolean isActive = Boolean.TRUE;

	public AnalyticCaseSetServiceDTO getAnalyticCaseSetServiceDTO() {
		return new AnalyticCaseSetServiceDTO(id, communityId, languageId, serviceId, serviceName,
				caseStatusId, caseStatus, count, createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
