package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentLinking;

import lombok.Data;

@Data
public class UpdateRegimenRequest {

	private Long regimenId;
	
	private String regimenName;
	
	private List<TreatmentLinking> treatmentList;

	private Boolean isactive;
}
