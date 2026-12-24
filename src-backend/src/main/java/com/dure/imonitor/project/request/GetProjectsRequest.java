package com.dure.imonitor.project.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GetProjectsRequest {

	@NotBlank
	private String communityId;

	private String q;
	/** UPCOMING | ACTIVE | COMPLETED */
	private String status;
	private Long stateId;
	private Boolean includeArchived = Boolean.FALSE;
	private Boolean includeLegacy = Boolean.TRUE;
	private Integer limitFrom = 0;
	private Integer limitTo = 50;
}
