package com.dure.imonitor.project.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BackfillProjectIdsRequest {

	@NotBlank
	private String communityId;

	@NotNull
	private Long projectId;
}
