package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data
public class GetProvinceDistrictListRequest {

	private String communityId;
	private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;
	private Boolean isactive = true;
	
}
