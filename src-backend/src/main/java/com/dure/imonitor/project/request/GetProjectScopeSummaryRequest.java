package com.dure.imonitor.project.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GetProjectScopeSummaryRequest {

	@NotBlank
	private String communityId;

	private List<Long> projectIds;
}
