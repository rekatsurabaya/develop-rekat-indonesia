package com.dure.imonitor.community.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.dure.imonitor.community.pojo.BrandingDetails;
import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CommunityBrandingDTO extends BaseDTO{

		
		private Integer id;
		private String communityId;
		private List<BrandingDetails> brandingDetails;
		private Boolean isLogoVisible = Boolean.TRUE;
		private LocalDateTime lastsync;
		
	
}
