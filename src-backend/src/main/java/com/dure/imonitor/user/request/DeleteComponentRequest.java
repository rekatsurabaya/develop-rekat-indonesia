package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class DeleteComponentRequest {

	private String communityId;
	private Long componentId;
	private Long parentComponentId;
	private String section;

}
