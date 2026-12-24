package com.dure.imonitor.social.dto;

import java.util.List;

import com.dure.imonitor.community.pojo.CommunityLanguageLinking;
import com.dure.imonitor.community.response.CommunityListResponse;
import com.dure.imonitor.user.pojo.ComponentVariables;

import lombok.Data;

@Data
public class ResponseObjectList{

private List<ComponentVariables> componentList;
private List<CommunityLanguageLinking> languageList;
private List<CommunityListResponse> communityList;
}