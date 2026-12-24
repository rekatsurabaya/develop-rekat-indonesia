package com.dure.imonitor.social.dto;

import java.util.Date;
import java.util.Map;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class VoicebotPhrasesDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Integer componentId;
	private String componentName;
	private JSONArray phrases;
	private String freeText;
	private Map<String,String> talkBackBasedOnQuestions;
	private Long languageId;
	
	public VoicebotPhrasesDTO(Long id, String communityId, Integer componentId, String componentName,JSONArray phrases,String freeText,Map<String,String> talkBack, Long languageId, Date createdDate,
			Date lastModifiedDate) {

		this.id = id;
		this.communityId = communityId;
		this.componentId = componentId;
		this.componentName = componentName;
		this.phrases = phrases;
		this.freeText = freeText;
		this.talkBackBasedOnQuestions = talkBack;
		this.languageId = languageId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	public VoicebotPhrasesDTO() {
	}
}