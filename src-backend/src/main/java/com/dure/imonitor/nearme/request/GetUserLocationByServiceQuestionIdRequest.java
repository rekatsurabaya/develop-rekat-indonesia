package com.dure.imonitor.nearme.request;

import java.util.Date;

import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class GetUserLocationByServiceQuestionIdRequest {

	private String communityId;
	private Long languageId;
	private Long serviceId;
	private Long questionId;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date dateFrom;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date dateTo;
	private Boolean userSpecificData = Boolean.FALSE;
	private GlobalFilters globalFilters;
	private Boolean drillDownDataFlag = Boolean.FALSE;
	private Boolean countryLevelDrilldown = Boolean.TRUE;
	private Boolean provinceLevelDrilldown = Boolean.FALSE;
	private Boolean districtLevelDrilldown = Boolean.FALSE;
	private String countryISOCode;
	private String provinceISOCode;
	private String districtISOCode;
	private Boolean showAllData = Boolean.FALSE;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;
}
