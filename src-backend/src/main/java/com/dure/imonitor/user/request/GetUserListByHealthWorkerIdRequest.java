package com.dure.imonitor.user.request;

import lombok.Data;

@Data
public class GetUserListByHealthWorkerIdRequest {

	private String communityId;
	private Long healthWorkerId;
	private Integer limitFrom;
	private Integer limitTo;
	private Long searchUserId;
}
