package com.dure.imonitor.dynamicdashboard.pojo;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class FilterCriteria {


	private List<LocationCriteria> locationCriteria;
	private List<Long> questionList;
	private List<Long> serviceIdList;
	private List<String> channels;
	private Map<String, String> fromDate;
	private Map<String, String> toDate;
}
