package com.dure.imonitor.opendashboard.pojo;

import java.util.List;

import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class GlobalFilter {
	private List<String> surveyCategory;
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	private DateFilter dateFilter;
	private Long questionId;
	private String districtFilter;
	private String districtValue;
	private Long depQuestionId;
	private String healthFacilityFilter;
	private String healthFacilityValue;

}
