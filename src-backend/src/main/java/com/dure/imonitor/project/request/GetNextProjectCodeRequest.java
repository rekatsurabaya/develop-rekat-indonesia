package com.dure.imonitor.project.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GetNextProjectCodeRequest {

	@NotBlank
	private String communityId;

	private Integer year;
}
