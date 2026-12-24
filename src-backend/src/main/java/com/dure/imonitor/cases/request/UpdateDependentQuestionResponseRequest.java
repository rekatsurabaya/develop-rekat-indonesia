package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.DependentQuestionData;

import lombok.Data;

@Data
public class UpdateDependentQuestionResponseRequest {
	
	private String communityId;
	
	private List<DependentQuestionData> dependentQuestionData ;
	

}
