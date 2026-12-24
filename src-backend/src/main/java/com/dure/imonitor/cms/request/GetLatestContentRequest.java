package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class GetLatestContentRequest {

	private String commuityId;
	private Integer languageId;
}
