package com.dure.imonitor.user.response;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCountryListResponse {

	private Set<String> countryObject;
}
