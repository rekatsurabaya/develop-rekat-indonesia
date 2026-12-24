package com.dure.imonitor.master.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_countryISOMapping")
public class CountryISOMapping extends BaseDocument{
	
	@Transient
	public static final String SEQUENCE_NAME = "country_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed

	@NotNull
	private String communityId;	
	
	
	private Map<String, String> countryLevel = new HashMap<String,String>();
	
}
