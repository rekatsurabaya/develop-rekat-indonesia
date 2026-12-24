package com.dure.imonitor.nearme.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "nearme_extension_category_data")
public class NearmeExtensionCategoryData {
	@Transient
	public static final String SEQUENCE_NAME = "nearme_extension_category_data_sequence";

	@Id
	@Indexed(unique = true)
	private long id;
	
	private String categoryName;
	
	private boolean isactive;
}
