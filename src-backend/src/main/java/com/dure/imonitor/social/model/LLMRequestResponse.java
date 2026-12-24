package com.dure.imonitor.social.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Document(collection = "llm_request_response")
public class LLMRequestResponse extends BaseDocument {
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	private String socialUID;

	private Long userId;

	private String socialChannel;

	private String llmRequest;

	private String llmResponse;

	private Boolean isActive=true;

}
