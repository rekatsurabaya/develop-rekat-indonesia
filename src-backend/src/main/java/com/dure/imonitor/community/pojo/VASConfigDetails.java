package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class VASConfigDetails {
	private String serviceType;
	private String ussdProvider;
	private String ussdServiceCode;
	private String ivrAccountSid;
	private String ivrAuthToken;
	private String ivrFromNumber;
	private String smsAccountSid;
	private String smsAuthToken;
	private String smsFromNumber;
	private String ivrProvider;
	private String smsProvider;
}
