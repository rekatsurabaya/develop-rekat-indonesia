package com.dure.imonitor.core.requestGenerator;

import lombok.Data;

@Data
public class RequestNotification {

	private String body;
	
	private String title;
	
	private RequestData data;
	
}
