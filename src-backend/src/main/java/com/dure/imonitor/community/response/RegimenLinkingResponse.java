package com.dure.imonitor.community.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegimenLinkingResponse {

	private Long regimenLinkingId;
		
	private Long regimenId;
	
	private String regimenName;
	
	private List<TreatmentLinkingResponse> treatmentLinkingList;
	
}
