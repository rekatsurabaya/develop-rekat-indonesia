package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import lombok.Data;
@Data
public class CaseMutliMediaDetailsForServiceResponse {
	
	private Map<Long,List<String>> multiMediaDetails;
	

}
