package com.dure.imonitor.community.response;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentConfiguration;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TreatmentLinkingResponse {

	private Long treatmentId;
	
	private String treatmentName;
	
	private String disease;

	private Long numberOfDays;
	
	private List<TreatmentConfiguration> medicineList;
}
