package com.dure.imonitor.cases.request;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FilterCriteriaBasedOnLocations {

	private List<String> country;
	private List<String> province;
	private List<String> district;
	
}
