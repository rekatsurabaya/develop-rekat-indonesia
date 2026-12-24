package com.dure.imonitor.community.request;

import java.util.List;

import lombok.Data;

@Data
public class MapRegimenCommunityRequest {

	private String communityId;
	
	private List<RegimenLinking> regimenLinkingList;
	
	private Boolean isactive = Boolean.TRUE;
}
