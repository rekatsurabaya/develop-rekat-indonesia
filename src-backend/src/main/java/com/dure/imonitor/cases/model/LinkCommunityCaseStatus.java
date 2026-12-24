package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.LinkCommunityCaseStatusDTO;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "link_community_casestatus")
public class LinkCommunityCaseStatus extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "link_community_casestatus_sequence";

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

	
	public LinkCommunityCaseStatusDTO getLinkCommunityCaseStatusDTO() {
		return new LinkCommunityCaseStatusDTO(id, communityId, caseStatusId, caseStatus,
				createdDate, lastModifiedDate, createdBy, lastModifiedBy);
	}

}
