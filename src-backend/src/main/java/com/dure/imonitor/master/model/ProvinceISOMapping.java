package com.dure.imonitor.master.model;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "master_provinceISOMapping")
public class ProvinceISOMapping {
	@Transient
	public static final String SEQUENCE_NAME = "province_sequence";

	@Id
	private Long provinceId;
	
	@NotBlank
	@Size(max = 20)
	@Indexed

	@NotNull
	private String communityId;	
	
	private String countryName;
	
	private Map<String, String> provinceLevel = new HashMap<String,String>();
}
