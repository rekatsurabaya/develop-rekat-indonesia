package com.dure.imonitor.nearme.response;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.dure.imonitor.community.dto.IndicatorCounters;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(Include.NON_NULL)
public class GetNearmeWiseCasesCountResponse implements Serializable {
	private Long facilityId;
	
	private String facilityName;
	
	private String district;
	
	private String state;
	
	private String phone;
	
	private Integer countOfCasesRaised;
	
	private Integer countofPeopleReported;
	
	
	private Map<Long,List<Long>> barrierwiseCount;
	
	
	private Map<String,Set<Long>> indicatorWiseUser;
	
	private Date lastIssueReported;
	
	
	//newly Added
	private Map<Long,IndicatorCounters> indicatorCount;
	
	private Long surveyCount; //added for atmkenya
	

	private String code;
	private String latitude;
	private String longitude;
	private String type;
	private Integer totalIndicatorWiseUsers;

	
	public GetNearmeWiseCasesCountResponse(Long facilityId, String facilityName,String code , String latitude, String longitude, String type, Map<Long,IndicatorCounters> indicatorCount) {
		super();
		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.code = code;
		this.latitude = latitude;
		this.longitude = longitude;
		this.type = type;
		this.indicatorCount = indicatorCount;
	}



	public GetNearmeWiseCasesCountResponse(Long facilityId, String facilityName, String district, String state,
			String phone, Integer countOfCasesRaised, Integer countofPeopleReported,
			Map<Long, List<Long>> barrierwiseCount, Date lastIssueReported) {
		super();
		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.district = district;
		this.state = state;
		this.phone = phone;
		this.countOfCasesRaised = countOfCasesRaised;
		this.countofPeopleReported = countofPeopleReported;
		this.barrierwiseCount = barrierwiseCount;
		this.lastIssueReported = lastIssueReported;
	}



	public GetNearmeWiseCasesCountResponse(Long facilityId, String facilityName, Integer countOfCasesRaised,
			Integer countofPeopleReported, Integer totalIndicatorWiseUsers, String code, String latitude, String longitude, String type,Map<String, Set<Long>> indicatorWiseUser) {
		super();
		this.facilityId = facilityId;
		this.facilityName = facilityName;
		this.countOfCasesRaised = countOfCasesRaised;
		this.countofPeopleReported = countofPeopleReported;
		this.totalIndicatorWiseUsers = totalIndicatorWiseUsers;
		this.code = code;
		this.latitude = latitude;
		this.longitude = longitude;
		this.type = type;
		this.indicatorWiseUser = indicatorWiseUser;
	}


	

}
