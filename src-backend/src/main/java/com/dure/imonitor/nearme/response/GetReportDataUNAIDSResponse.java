package com.dure.imonitor.nearme.response;

import java.util.List;

import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;

import lombok.Data;

@Data
public class GetReportDataUNAIDSResponse {
	
	private List<MasterFacilitySurveyLinking> filteredMaster;
}
