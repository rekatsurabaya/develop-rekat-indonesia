package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.model.ServiceIndicatorData;

import lombok.Data;

@Data
public class ServiceIndicatorDataResponse {
	private List<ServiceIndicatorData> serviceIndicatorDataList;
}
