package com.dure.imonitor.rasabot.model;

import lombok.Data;

@Data
public class ParseData {
	private Intent intent;
	private String text;
	private String message_id;
	private Object response_selector;
	
}
