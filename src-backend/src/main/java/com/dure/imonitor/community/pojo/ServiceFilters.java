package com.dure.imonitor.community.pojo;

import java.util.List;

import com.dure.imonitor.getinvolved.response.GetQuestionsByServiceResponse;

import lombok.Data;

@Data
public class ServiceFilters {
	
	private List<GetQuestionsByServiceResponse> serviceQuestions;

}
