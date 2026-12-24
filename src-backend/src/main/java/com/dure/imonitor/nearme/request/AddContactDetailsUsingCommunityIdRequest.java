package com.dure.imonitor.nearme.request;

import lombok.Data;

@Data
public class AddContactDetailsUsingCommunityIdRequest {
	private String communityId;
	private String state;
	private String code;
	private String category;
	private String personName;
	private String personContactNumber;
	private Integer languageId;
}
