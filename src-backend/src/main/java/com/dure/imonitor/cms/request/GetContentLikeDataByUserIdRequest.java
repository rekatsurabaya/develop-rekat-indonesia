package com.dure.imonitor.cms.request;

import java.util.List;

import lombok.Data;

@Data
public class GetContentLikeDataByUserIdRequest {

	private Long userId;
	private String communityId;
	private List<Long> contentIds;
}
