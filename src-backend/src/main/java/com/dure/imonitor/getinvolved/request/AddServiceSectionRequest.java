package com.dure.imonitor.getinvolved.request;

import com.dure.imonitor.getinvolved.pojo.SectionDetails;

import lombok.Data;

@Data
public class AddServiceSectionRequest {
	 	private String communityId;
	    private Long serviceId;
	    private Long sectionId;
	    private SectionDetails sectionDetails;
	    private Boolean isActive= Boolean.TRUE;
}
