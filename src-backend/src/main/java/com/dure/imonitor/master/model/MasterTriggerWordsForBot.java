package com.dure.imonitor.master.model;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;


@Data
@ToString
@Document(collection = "master_triggerWords")
public class MasterTriggerWordsForBot extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "masterTrigger_sequence";

	@Id
	@Indexed(unique = true)
	private long id;

	private JSONArray triggerWords;
	
	private Long languageId;
	
	private Boolean isActive;

	public MasterTriggerWordsForBot(long id,JSONArray triggerWords, Long languageId) {
		super();
		this.id = id;
		this.triggerWords = triggerWords;
		this.languageId = languageId;
	}
	
	public MasterTriggerWordsForBot() {
		
	}

}