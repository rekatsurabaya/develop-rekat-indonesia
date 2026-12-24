package com.dure.imonitor.user.pojo;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegistratioMappingInfo {

	private String parentRegion;
	
	private String parentQuestionTitle;
	
	private Map<Integer, String> parentOptionMap;
	
	private String parentResponse;
	
	private Long dependentQuestionId;
	
	private String dependentQuestionTitle;
	
	private Map<Integer, String> dependentOptionMap;
	
	private String dependantResponse;
}
