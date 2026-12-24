package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.community.pojo.BrandingDetails;

import lombok.Data;

@Data
public class CommunityBrandingUpdateRequest {


	private String communityId;
	private List<BrandingDetails> brandingDetails;
	private Boolean isLogoVisible = Boolean.TRUE;
}
