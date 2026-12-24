package com.dure.imonitor.nearme.response;

import java.util.List;

import com.dure.imonitor.nearme.model.Nearme;

import lombok.Data;

@Data
public class GetNearmeForCloneByCommunityIdResponse {

	private List<Nearme> nearmeList;
	
}
