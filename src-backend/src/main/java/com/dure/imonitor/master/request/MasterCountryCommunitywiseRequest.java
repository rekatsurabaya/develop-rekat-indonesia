package com.dure.imonitor.master.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MasterCountryCommunitywiseRequest {
	String communityId;
	int levelId;
	String countryisocode;
	Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
}
