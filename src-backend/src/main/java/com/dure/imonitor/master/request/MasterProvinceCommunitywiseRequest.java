package com.dure.imonitor.master.request;


	import lombok.Data;

	@Data
	public class MasterProvinceCommunitywiseRequest {
		String communityId;
		int levelId;
		Long countryId;
		String countryisocode;
		Long roleId;
		private Boolean isDefaultFilters = Boolean.TRUE;
		
	}


