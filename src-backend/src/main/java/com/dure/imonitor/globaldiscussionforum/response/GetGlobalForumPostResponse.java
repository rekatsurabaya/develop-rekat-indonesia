package com.dure.imonitor.globaldiscussionforum.response;

	import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

	@Data
	@AllArgsConstructor
	public class GetGlobalForumPostResponse {

		private Long id;
		
		private Long globalForumId;

		private String communityId;
		
		private Long userId;

		private String userName;
		
		private Long languageId;

		private Boolean isactive;

		private String content;
		
		private String title;
		
		private Long numberOfParentComments;
		
		private List<Long> tags;
		
		private Date createdDate;
		
		private Boolean isLiked;
		
		private Integer likedCount;
		
		private String avatar;
		private String country;
		private String imageVideo;


	}
