package com.dure.imonitor.master.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.master.pojo.Section;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Data
@AllArgsConstructor
@ToString
@NoArgsConstructor
@Document(collection = "master_pages")
public class MasterPages extends BaseDocument {
	@Transient
	public static final String SEQUENCE_NAME = "masterPages_sequence";
	
	
	@Id
	private Long id;
	
	@NotNull
	private String pagename;
	
	private List<Section> sectiondetails;
	
	private Boolean isactive;
	
	

	

}
