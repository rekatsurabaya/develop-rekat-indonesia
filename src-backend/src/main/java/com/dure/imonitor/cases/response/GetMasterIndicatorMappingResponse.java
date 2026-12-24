package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.MasterIndicatorMapping;

import lombok.Data;

@Data
public class GetMasterIndicatorMappingResponse {
	private List<MasterIndicatorMapping> masterIndicatorMappingList;

}
