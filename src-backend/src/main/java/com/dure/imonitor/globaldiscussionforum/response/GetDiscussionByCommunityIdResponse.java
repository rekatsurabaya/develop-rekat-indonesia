package com.dure.imonitor.globaldiscussionforum.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDiscussionByCommunityIdResponse {

	private Long id;

	private String communityId;

	private String groupName;

	private String label;

	private Boolean isactive;

	private String forumDescription;

	private String organisation;

}
