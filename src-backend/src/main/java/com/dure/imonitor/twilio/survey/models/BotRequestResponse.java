package com.dure.imonitor.twilio.survey.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
public class BotRequestResponse {
	

	
	@JsonInclude(Include.NON_NULL)
	private String recipient_id;
	
	@JsonInclude(Include.NON_NULL)
	private String text;

}
