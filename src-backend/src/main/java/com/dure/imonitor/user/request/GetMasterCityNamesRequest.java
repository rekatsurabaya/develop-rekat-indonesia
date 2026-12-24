package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class GetMasterCityNamesRequest {

	private Long countryId;
	private List<Long> provinceId;
}
