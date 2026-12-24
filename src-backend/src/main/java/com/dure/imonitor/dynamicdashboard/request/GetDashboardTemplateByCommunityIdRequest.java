package com.dure.imonitor.dynamicdashboard.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetDashboardTemplateByCommunityIdRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

}
