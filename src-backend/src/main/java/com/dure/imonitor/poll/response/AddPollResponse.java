package com.dure.imonitor.poll.response;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddPollResponse {

	private Long id;

	private String communityId;

	private String pollName;

	private Map<Long, String> options;

	private Boolean isActive;

}
