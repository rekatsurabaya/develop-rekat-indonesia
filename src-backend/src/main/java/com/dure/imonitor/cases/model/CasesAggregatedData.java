package com.dure.imonitor.cases.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.CasesQuestions;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "casesAggregatedData")
@JsonInclude(Include.NON_NULL)
public class CasesAggregatedData extends BaseDocument{
	
	@Transient
    public static final String SEQUENCE_NAME = "cases_aggregated_data_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String communityId;
	
	private Long caseId;
	
	private Long serviceId;
	
	private UserAggregatedData userAggregatedData;
	
	private LocationDetails locationDetails;
	
	private List<CasesQuestions> casesQuestionsList;
	
	private CaseStatus caseStatus;
	
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	
	private Long healthWorkerId;
	
	private String healthWorkerUsername;
	
	private String channel;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Date caseRaisedDate;
	
	private Date caseModifiedDate;

	/** Copied from source caseset_service at aggregation write time */
	private List<Long> projectIds;

	public CasesAggregatedData(Long id, @NotNull String communityId, Long caseId,Long serviceId, UserAggregatedData userAggregatedData,
			LocationDetails locationDetails, List<CasesQuestions> casesQuestionsList, CaseStatus caseStatus,
			NearmeCaseIdDetails nearmeCaseIdDetails, Long healthWorkerId, String healthWorkerUsername, String channel,
			Boolean isActive,Date caseRaisedDate, Date caseModifiedDate,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.caseId = caseId;
		this.serviceId = serviceId;
		this.userAggregatedData = userAggregatedData;
		this.locationDetails = locationDetails;
		this.casesQuestionsList = casesQuestionsList;
		this.caseStatus = caseStatus;
		this.nearmeCaseIdDetails = nearmeCaseIdDetails;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUsername = healthWorkerUsername;
		this.channel = channel;
		this.isActive = isActive;
		this.caseRaisedDate = caseRaisedDate;
		this.caseModifiedDate = caseModifiedDate;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	
	
}
