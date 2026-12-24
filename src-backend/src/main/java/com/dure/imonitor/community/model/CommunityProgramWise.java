package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.CommunityProgram;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "community_program")
@AllArgsConstructor
@NoArgsConstructor
public class CommunityProgramWise {
	
	@Transient
    public static final String SEQUENCE_NAME = "communityprogram_sequence";

	@Id
	private Long id;
	
	private String programName;
	
	private List<CommunityProgram> communities;

}
