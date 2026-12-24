package com.dure.imonitor.twilio.survey.models;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
public class Question {
	@Transient
	public static final String SEQUENCE_NAME = "Question_sequence";

	List<Response> responses = new ArrayList<Response>();
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private long id;

	private String body;

	private String type;

	private Long surveyId;

	private Date date;
	private String description;

	public Question() {
	}

	public Question(String body, String type, Long survey, Date date) {
		this.body = body;
		this.type = type;
		this.surveyId = survey;
		this.date = date;
	}
	public Question(String body, String type, Long survey, Date date,String description) {
		this.body = body;
		this.type = type;
		this.surveyId = survey;
		this.date = date;
		this.description=description;
	}

}
