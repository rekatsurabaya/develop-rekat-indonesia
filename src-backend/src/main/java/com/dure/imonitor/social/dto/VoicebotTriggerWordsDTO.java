package com.dure.imonitor.social.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class VoicebotTriggerWordsDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private JSONArray triggerWords;
	private Long languageId;

	public VoicebotTriggerWordsDTO(Long id, String communityId,JSONArray triggerWords, Long languageId, Date createdDate,
			Date lastModifiedDate) {

		this.id = id;
		this.communityId = communityId;
		this.triggerWords = triggerWords;
		this.languageId = languageId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	public VoicebotTriggerWordsDTO() {
	}

}

