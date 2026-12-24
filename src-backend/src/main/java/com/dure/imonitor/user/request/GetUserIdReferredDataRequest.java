package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserIdReferredDataRequest {

	private String communityId;
	private Integer languageId;
}
