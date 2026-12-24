package com.dure.imonitor.getinvolved.request;

import java.util.List;

import lombok.Data;

@Data
public class QuestionListServiceForCloning {

	private String communityId;
	private Long languageId;
	private Long serviceId;
	private List<Long> questions;

}
