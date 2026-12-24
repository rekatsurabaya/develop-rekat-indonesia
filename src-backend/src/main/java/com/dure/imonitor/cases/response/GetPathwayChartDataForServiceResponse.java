package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.pojo.MasterServiceParentChildQuestionData;

import lombok.Data;

@Data
public class GetPathwayChartDataForServiceResponse {
	private Map<Long,Map<String,List<MasterServiceParentChildQuestionData>>> languageMasterServiceParentChildQuestionData;
}
