package com.dure.imonitor.project.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class GetAssignableItemsRequest {

	@NotBlank
	private String communityId;

	/** SERVICE | SURVEY | ALL */
	private String itemType = "ALL";
	private String q;
	private Long languageId = 1L;
}
