package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.Province;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "community_province")
@AllArgsConstructor
@NoArgsConstructor
public class CommunityProvince {
	
	@Transient
    public static final String SEQUENCE_NAME = "communityprovince_sequence";
	
	@Id
	private Long id;

	private String communityId;
	
	private Long languageId;
	
	private List<Province> provinceList;
	
	private Boolean isactive = Boolean.TRUE;
}
