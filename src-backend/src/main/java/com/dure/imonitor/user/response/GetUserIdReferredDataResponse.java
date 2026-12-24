package com.dure.imonitor.user.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetUserIdReferredDataResponse {
	private Map<Long,String> userIdReferredData;
}
