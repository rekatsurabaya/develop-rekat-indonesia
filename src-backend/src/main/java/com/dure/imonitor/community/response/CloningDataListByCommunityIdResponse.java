package com.dure.imonitor.community.response;

import java.util.List;
import java.util.Set;

import com.dure.imonitor.community.pojo.AvatarDataForCloning;
import com.dure.imonitor.community.pojo.ForumGroupDataForCloning;
import com.dure.imonitor.community.pojo.NearMeDataForCloning;
import com.dure.imonitor.community.pojo.ServiceDataForCloning;
import com.dure.imonitor.community.pojo.SurveyDataForCloning;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CloningDataListByCommunityIdResponse {

	private Set<String> contentTypeList;
	private List<ServiceDataForCloning> serviceList;
	private List<SurveyDataForCloning> surveyList;
	private List<AvatarDataForCloning> avtaarList;
	private List<ForumGroupDataForCloning> forumgroupList;
	private List<NearMeDataForCloning> nearmeList;

}
