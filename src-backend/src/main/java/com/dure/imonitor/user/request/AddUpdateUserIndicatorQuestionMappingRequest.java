package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.UserIndicatorQuestionMapping;

import lombok.Data;

@Data
public class AddUpdateUserIndicatorQuestionMappingRequest {
	private Long id;
	private String communityId;
	private List<UserIndicatorQuestionMapping> userIndicatorQuestionMapping;
}
