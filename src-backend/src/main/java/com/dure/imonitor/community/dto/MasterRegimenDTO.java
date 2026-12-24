package com.dure.imonitor.community.dto;

import java.util.List;

import com.dure.imonitor.community.model.TreatmentLinking;
import com.dure.imonitor.core.dto.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MasterRegimenDTO extends BaseDTO{

	private Long id;
	
	private String regimenName;
	
	private List<TreatmentLinking> treatmentList;
	
	private Boolean isactive = Boolean.TRUE;

}
