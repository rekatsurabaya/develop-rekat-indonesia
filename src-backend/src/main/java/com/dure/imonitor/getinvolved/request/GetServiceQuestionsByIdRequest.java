package com.dure.imonitor.getinvolved.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetServiceQuestionsByIdRequest {

	@NotNull(message = "ServiceId cannot be blank")
	private Long serviceId;

	@NotNull(message = "QuestionId cannot be blank")
	private Long questionId;

}
