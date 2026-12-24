package com.dure.imonitor.social.model;

import java.util.Map;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.social.dto.VoicebotPhrasesDTO;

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
@Document(collection = "voicebot_phrases")
public class VoicebotPhrases extends BaseDocument {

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

	private Integer componentId;

	private String componentName;
	
	private JSONArray phrases;

	private String freeText;

	private Map<String,String> talkBackBasedOnQuestions;
	
	private Long languageId;

	public VoicebotPhrases(long id, @NotBlank @Size(max = 20) @NotNull String communityId, Integer componentId,
			String componentName,JSONArray phrases,String freeText,Map<String,String> talkBackBasedOnQuestions,Long languageId) {
		this.id = id;
		this.communityId = communityId;
		this.componentId = componentId;
		this.componentName = componentName;
		this.phrases = phrases;
		this.freeText = freeText;
		this.talkBackBasedOnQuestions = talkBackBasedOnQuestions;
		this.languageId = languageId;
	}
	
	public VoicebotPhrasesDTO getVoicebotPhrasesDTO() {
		return new VoicebotPhrasesDTO(id, communityId, componentId, componentName,phrases, freeText, talkBackBasedOnQuestions, languageId, createdDate, lastModifiedDate);
	}

	public VoicebotPhrases() {
		
	}

}
