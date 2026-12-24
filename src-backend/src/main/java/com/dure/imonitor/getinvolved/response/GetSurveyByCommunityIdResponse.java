package com.dure.imonitor.getinvolved.response;

import java.util.List;

import com.dure.imonitor.getinvolved.pojo.Location;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSurveyByCommunityIdResponse {

    private Long id;
    private String communityId;
    private String name;
    private String status;
    private String channelType;
	private Location location;
	private String description;
	private String iconUrl;
	private Long sequenceId;
	private Boolean isSectionEnabled;
	private Boolean isActive;
	private Boolean isAIspecific = Boolean.FALSE;
	private Boolean surveyScoreFlag=Boolean.FALSE;
	private String roleType;
	private Long roleId;
	private Boolean specialSurvey;
	private Long masterCategory ;
	
	private String categoryName;
	
	//SR verification addon FLag
	private Boolean enableSRVerification = Boolean.FALSE;
	private List<String> categoryNameList;
	private Boolean isVisibleforApp = Boolean.TRUE;
}
