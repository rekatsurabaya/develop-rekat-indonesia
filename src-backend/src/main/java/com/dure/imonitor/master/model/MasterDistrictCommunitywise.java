package com.dure.imonitor.master.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "master_districtCommunitywise")
@AllArgsConstructor
@NoArgsConstructor
public class MasterDistrictCommunitywise {
	@Transient
	public static final String SEQUENCE_NAME = "master_districtCommunitywise_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
  private String districtname;

	private Long districtid;
	private String districtisocode;
	private String communityId;

	private Long countryid;
	private String countryName;
	private Long provinceid;
	private String provinceName;
	private Integer levelId;
	
	private Boolean isActive = Boolean.TRUE;
	
	private JSONArray districtaliasname;
	
	private String districtisocode2;
	private String userName;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;

}
