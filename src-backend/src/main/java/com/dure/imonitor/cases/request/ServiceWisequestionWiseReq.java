package com.dure.imonitor.cases.request;

import java.util.List;

import lombok.Data;

@Data
public class ServiceWisequestionWiseReq {
	private String communityId;
	private Long serviceId;
	private Long questionId;
	private List<String> response;

}
