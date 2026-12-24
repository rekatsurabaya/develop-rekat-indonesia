package com.dure.imonitor.user.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetUniqueUserDataChannelWiseResponse {
	private Map<String,Long> channelWiseUniqueUserMap;
	private Map<String,Long> MobileAppUniqueUserMap;
}
