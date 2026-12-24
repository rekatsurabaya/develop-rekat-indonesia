package com.dure.imonitor.getconnected.request;

import lombok.Data;

@Data
public class GetIconByCommunityIdRequest {

	private String communityId;
	private Boolean isactive;
	private Boolean hardReload = Boolean.FALSE;
	private Long roleId;
	private String selectedOption;
	private Long surveyId;
	private Boolean syncCommunityExcel;
    private Boolean syncServiceExcel;
    private Boolean syncReportExcel;
	
}
