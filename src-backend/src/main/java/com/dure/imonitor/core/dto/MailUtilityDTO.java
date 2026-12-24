package com.dure.imonitor.core.dto;

import java.io.File;

import lombok.Data;

@Data
public class MailUtilityDTO {

	private String host;
	private String port;
	private String from;
	private String fromAddress;
	private String toAddress;
	private String ccAddress ;
	private String bccAddress;
	private String subject;
	private String body;
	private File[] files;
	
	public MailUtilityDTO( String fromAddress, String toAddress, String ccAddress, String subject,
			String body) {
		super();
		this.fromAddress = fromAddress;
		this.toAddress = toAddress;
		this.ccAddress = ccAddress;
		this.subject = subject;
		this.body = body;
	}
	public MailUtilityDTO() {
	}
}
