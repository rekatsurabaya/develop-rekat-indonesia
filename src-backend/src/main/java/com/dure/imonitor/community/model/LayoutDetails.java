package com.dure.imonitor.community.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "master_LayoutDetails")
public class LayoutDetails extends BaseDocument {

	
	@Transient
	public static final String SEQUENCE_NAME = "layout_details_sequence";
	@Id
	@Indexed(unique = true)
	private Long id;
	private String layoutName;
	public LayoutDetails(Long id, String layoutName) {
		this.id = id;
		this.layoutName = layoutName;
	}
	public LayoutDetails() {
		// TODO Auto-generated constructor stub
	}
	
	
}
