package com.dure.imonitor.nearme.request;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetNearmeByNameRequest {

	private String facilityName;
	private String communityId;
	private Integer isactive;
	private Integer languageId = Constants.DEFAULT_LANGUAGE_ID.intValue();
	private String country;
    private String state;
    private String district;
}
