package com.dure.imonitor.cases.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.WorkflowCommunityCaseStatusDTO;
import com.dure.imonitor.cases.pojo.CaseStatusDetails;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "workflow_community_casestatus")
public class WorkflowCommunityCaseStatus extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "workflow_community_casestatus_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	
	@Indexed
	private Integer caseStatusId;
	
	private String caseStatus;
	
	List<CaseStatusDetails> caseStatusList;
	
	public WorkflowCommunityCaseStatusDTO getWorkflowCommunityCaseStatusDTO() {
		return new WorkflowCommunityCaseStatusDTO(id, communityId, caseStatusId, caseStatus, caseStatusList,
				createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
