package com.dure.imonitor.master.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.sf.json.JSONArray;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Document(collection = "master_country")
public class MasterCountry extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_country_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String countryname;
	private String countryisocode;


	private Long countryid;
	private Integer levelId;
	
	private Boolean isActive = Boolean.TRUE;
	
	private JSONArray countryaliasname;
	
	

	
	


}
