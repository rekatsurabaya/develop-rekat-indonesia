package com.dure.imonitor.globaldiscussionforum.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
//@NoArgsConstructor
public class GetForumResponse {

	private Long id;
	private String communityId;
	private String forumName;
	private String label;
	private Long languageId;
	private Boolean isactive;
	private String forumDescription;
	private Long numberOfPosts;
	
//	public GetForumResponse(Long id, String communityId, String forumName, String label, Long languageId,
//			Boolean isactive, Integer numberOfPosts) {
//		this.id = id;
//		this.communityId = communityId;
//		this.forumName = forumName;
//		this.label = label;
//		this.languageId = languageId;
//		this.isactive = isactive;
//		this.numberOfPosts = numberOfPosts;
//}
}
