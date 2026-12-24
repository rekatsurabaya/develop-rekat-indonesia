package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class GetUserwiseAndCaseWiseCount {
	private Long serviceId;
	private String communityId;

}
