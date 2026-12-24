package com.dure.imonitor.cms.response;

import java.util.List;

import com.dure.imonitor.cms.pojo.Content;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class GetStaticContentResponse {

	private Long id;
	private String communityId;
	private Long contentId;
	private String contentName;
//	private String componentType;
//	private String componentStyle;
	private List<Content> contentList;
	private Integer languageid;
	private Boolean isactive;
	private Boolean likeEnable;
	private Boolean commentEnable;

}
