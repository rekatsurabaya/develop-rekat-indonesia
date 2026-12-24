package com.dure.imonitor.rasabot.model;

import lombok.Data;

@Data
public class ExcelReportData {

	private String applicantId;
	private String messageId;
	private String userMessage;
	private String botResponse;
	private String timeStamp;

}
