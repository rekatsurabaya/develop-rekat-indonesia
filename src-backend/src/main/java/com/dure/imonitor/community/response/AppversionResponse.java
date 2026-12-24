package com.dure.imonitor.community.response;

import com.dure.imonitor.core.constants.Constants;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppversionResponse {


	public AppversionResponse() {
	
	}

	private String appVersion = Constants.APP_VERSION;
	private Boolean forceUpdate = Boolean.FALSE;
	private Boolean softUpdate = Boolean.FALSE;
	private String forceUpdateText;
	
}
