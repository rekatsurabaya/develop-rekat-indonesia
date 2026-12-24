package com.dure.imonitor.nearme.response;

import java.util.List;

import com.dure.imonitor.nearme.service.pojo.CaseServiceDetails;

import lombok.Data;

@Data
public class CountOfServiceByNearmeIdResponse {

	private Long id;
	private List<CaseServiceDetails> countOfCaseServiceList;
}
