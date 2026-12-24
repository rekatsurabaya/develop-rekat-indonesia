package com.dure.imonitor.cases.response;

import java.util.LinkedList;
import java.util.Map;

import com.dure.imonitor.getinvolved.pojo.ServiceQuestionIndicatorData;

import lombok.Data;

@Data
public class GetParentChildQuestionDataResponse {
	private LinkedList <Map<Long,Map<Long,LinkedList<ServiceQuestionIndicatorData>>>> parentChildQuestionData;
}
