package com.dure.imonitor.nearme.response;

import java.util.List;
import java.util.Map;

import com.dure.imonitor.nearme.model.Nearme;

import lombok.Data;

@Data
public class GetNearmeListByServiceQuestionIdResponse {
	private List<Nearme> nearmeList;
	private Map<Long,List<NearmeMapData>> nearmeMapList;
	private List<Map<Long,Map<String,Integer>>> legendinfo;
}
