package com.dure.imonitor.rasabot.model;

import lombok.Data;

@Data
public class Events {

	private String event;
	private Double timestamp;
	private String name;
	private String confidence;
	private String policy;
	private String text;
	private String input_channel;
	private String message_id;
	private ParseData parse_data;
}
