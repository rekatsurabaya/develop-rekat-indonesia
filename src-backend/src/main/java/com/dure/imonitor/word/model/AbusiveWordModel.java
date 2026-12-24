package com.dure.imonitor.word.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "abusive_word")
public class AbusiveWordModel {

	@Transient
	public static final String SEQUENCE_NAME = "word_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private Long languageId;

	@NotNull
	private List<String> words;

	public AbusiveWordModel(Long languageId, List<String> words) {
		this.languageId = languageId;
		this.words = words;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getLanguageId() {
		return languageId;
	}

	public void setLanguageId(Long languageId) {
		this.languageId = languageId;
	}

	public List<String> getWords() {
		return words;
	}

	public void setWords(List<String> words) {
		this.words = words;
	}

}
