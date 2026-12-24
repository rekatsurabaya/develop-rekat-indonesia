package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetMontlyModuleWiseUsageDataRequest {
	private String communityId;
	private String year;
	private String channelType;
	private Boolean moduleWiseData = Boolean.FALSE;
}
