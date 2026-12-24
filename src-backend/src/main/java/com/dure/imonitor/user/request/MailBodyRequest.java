package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class MailBodyRequest {
	
	private String to;
	
	private String from;
	
	private String cc;
	
	private String body;
	
	private String subject;
	

}
