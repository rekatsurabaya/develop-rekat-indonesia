package com.dure.imonitor.user.response;

import lombok.Data;

@Data
public class GetVoiceBotInfoForUserResponse {

	private Boolean micEnabledforProduct = Boolean.FALSE;
	private Boolean micEnabledforCustom = Boolean.FALSE;
}
