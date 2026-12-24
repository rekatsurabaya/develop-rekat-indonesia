package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.getinvolved.model.MasterService;

import lombok.Data;

@Data
public class GetServiceUserDataChannelWiseResponse {
	private Map<String,List<CaseSetForService>> casesListAsPerChannel;
	private List<MasterService> masterServiceList;
	private Map<String,List<Map<String,Integer>>> casesCountAsPerChannel;
}
