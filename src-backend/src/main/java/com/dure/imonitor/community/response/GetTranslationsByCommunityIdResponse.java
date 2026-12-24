package com.dure.imonitor.community.response;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetTranslationsByCommunityIdResponse implements Serializable {

	private Long id;
	private String communityId;
	private String domain;
	private String page;
	private String labeltype;
	private Object label;
	private String locale;
	private Boolean isactive;
	
}
