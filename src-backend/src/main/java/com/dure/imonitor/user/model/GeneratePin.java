package com.dure.imonitor.user.model;

import org.joda.time.DateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "generatepin")
public class GeneratePin extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "generatepin_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String phoneNumber;

	@NotNull
	private String pin;
	private DateTime pinGeneratedTime;
	private Boolean pinValidated = Boolean.FALSE;
	private Boolean pinExpired = Boolean.FALSE;

}
