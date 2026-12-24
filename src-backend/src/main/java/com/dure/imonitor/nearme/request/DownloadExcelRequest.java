package com.dure.imonitor.nearme.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class DownloadExcelRequest {
	private String communityId;
	private Integer languageId =  Constants.DEFAULT_LANGUAGE_ID.intValue();
}
