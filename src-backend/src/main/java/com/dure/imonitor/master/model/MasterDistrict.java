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
@Document(collection = "master_district")
public class MasterDistrict extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_district_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String districtname;
	private Long districtid;
	private String districtisocode;
	
	private String username;

	private Long countryid;
	private Long provinceid;
	
	private Boolean isActive = Boolean.TRUE;
	
	private JSONArray districtaliasname;
	
}
