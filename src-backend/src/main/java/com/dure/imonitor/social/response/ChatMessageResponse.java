package com.dure.imonitor.social.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import lombok.Data;

@SuppressWarnings("serial")
@JsonIgnoreProperties(ignoreUnknown = true, value = { "hibernateLazyInitializer", "handler" })
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
@Data
public class ChatMessageResponse implements Serializable {

	private ChatReply[] messages;
	private String[] suggested;
	private String[] cards;
	private String status;

	

}
