package com.dure.imonitor.core.requestGenerator;

import java.io.Serializable;

import lombok.Data;

@Data
public class RequestObject implements Serializable{

	private static final long serialVersionUID = 1L;

	private String to;
	
	private RequestNotification notification;

	private String authorization;
	
	private Recipient recipient;
	
	private MessageFacebook message;

	private String socialUID;
}
