package com.dure.imonitor.master.response;

import java.util.List;

import com.dure.imonitor.master.model.MasterOrganization;

import lombok.Data;

@Data
public class GetOrganizationForCommunityResponse {

	private List<MasterOrganization> masterOrganizationList;
}
