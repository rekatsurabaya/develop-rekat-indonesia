package com.dure.imonitor.master.request;

import lombok.Data;

@Data
public class AddMasterISOCountryMappingRequest {
	private Long countryId;
	private Long provinceId;
	private String communityId;
	private String countryName;
	private String countryISOName;
	private String provinceName;
	private String provinceISOName;
	private boolean countryFlag;
	private boolean provinceFlag;
	
}
