package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class chatSessionCloseRequest {

	private String communityId;
	private Long chatId;
}
