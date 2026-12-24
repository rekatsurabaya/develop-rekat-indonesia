package com.dure.imonitor.project.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ArchiveProjectRequest {

	@NotBlank
	private String communityId;

	@NotNull
	private Long projectId;

	@NotNull
	private Boolean isArchived;
}
