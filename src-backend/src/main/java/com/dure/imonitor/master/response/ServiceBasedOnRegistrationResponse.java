package com.dure.imonitor.master.response;

import java.util.List;
import java.util.Set;

import com.dure.imonitor.getinvolved.response.GetServiceByCommunityIdResponse;

import lombok.Data;
@Data
public class ServiceBasedOnRegistrationResponse {
	
	    private Boolean showPopup = Boolean.FALSE;

	    private Set<Long> popupServices;

	    private Set<Long> nonPopUpServices;

	    private List<GetServiceByCommunityIdResponse> popupServiceDetailsList;
}
