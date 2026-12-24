package com.dure.imonitor.dynamicdashboard.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetTemplateSubSectionByTemplateSectionIdRequest {

	@NotNull(message = "TemplateSectionId cannot be blank")
	private Long templateSectionId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

}
