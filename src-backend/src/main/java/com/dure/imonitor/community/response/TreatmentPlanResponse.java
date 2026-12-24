package com.dure.imonitor.community.response;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class TreatmentPlanResponse {

	private Long adherenceId;
	
	private String regimenName;
	
	private Long regimenId;
	
	private List<TreatmentPlanDetails> treatmentDetailList;

	private String startDate;
	
	private String endDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date userEnrolledDate;

}
