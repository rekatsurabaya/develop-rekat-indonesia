package com.dure.imonitor.dynamicdashboard.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetTemplateSectionByTemplateIdRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "TemplateId cannot be blank")
	private Long templateId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

}
