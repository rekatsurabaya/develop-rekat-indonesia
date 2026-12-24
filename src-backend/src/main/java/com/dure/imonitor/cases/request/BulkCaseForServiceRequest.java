package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.BulkCaseForServiceData;

import lombok.Data;

@Data
public class BulkCaseForServiceRequest {

	private List<BulkCaseForServiceData> caseForServiceData;
	private String communityId;
}
