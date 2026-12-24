package com.dure.imonitor.opendashboard.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.opendashboard.pojo.ServiceWiseCount;

import lombok.Data;

@Data
public class GetCasesCountByServicesResponse {
	List<ServiceWiseCount> serviceWiseCount;
	Map<String,Long> caseServiceCount;
}
