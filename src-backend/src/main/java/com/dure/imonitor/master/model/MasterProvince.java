package com.dure.imonitor.master.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "master_province")
public class MasterProvince extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "master_province_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
  private String provincename;

	private Long provinceid;
	private String provinceisocode;

	private Long countryid;
	private Integer levelId;
	
	private Boolean isActive = Boolean.TRUE;
	
	private JSONArray provincealiasname;

}
