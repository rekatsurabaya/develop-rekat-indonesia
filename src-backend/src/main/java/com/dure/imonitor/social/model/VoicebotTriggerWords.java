package com.dure.imonitor.social.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.social.dto.VoicebotTriggerWordsDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;


@Data
@ToString
@Document(collection = "voicebot_triggerwords")
public class VoicebotTriggerWords extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "voicebotphrases_sequence";

	@Id
	@Indexed(unique = true)
	private long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	@NotNull
	private String communityId;
	
	private JSONArray triggerWords;
	
	private Long languageId;

	public VoicebotTriggerWords(long id, @NotBlank @Size(max = 20) @NotNull String communityId,
			JSONArray triggerWords,Long languageId) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.triggerWords = triggerWords;
		this.languageId = languageId;
	}
	
	public VoicebotTriggerWords() {
		
	}
	
	public VoicebotTriggerWordsDTO getVoicebotTriggerWordsDTO() {
		return new VoicebotTriggerWordsDTO(id, communityId, triggerWords, languageId, createdDate, lastModifiedDate);
	}
	
}
