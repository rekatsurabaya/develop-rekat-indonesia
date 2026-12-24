package com.dure.imonitor.nearme.response;
import java.util.List;
import java.util.Map;

import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetUserLocationByServiceQuestionIdResponse {
	private Map<Long,List<NearmeCaseIdDetails>> nearmeMapList;
	private Object nearmeMapData;
}
