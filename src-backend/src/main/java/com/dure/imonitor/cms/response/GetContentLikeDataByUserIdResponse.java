package com.dure.imonitor.cms.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetContentLikeDataByUserIdResponse {

	private Map<Long,Map<Long,Boolean>> contentLikeData;
}
