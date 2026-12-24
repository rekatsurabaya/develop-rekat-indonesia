package com.dure.imonitor.community.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CommunityLatLongResponse {
	
	private String communityId;

	private String latitude;

	private String longitude;
	
	private String defaultMapView;

}
