package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "master_regimen")
@NoArgsConstructor
@AllArgsConstructor
public class MasterRegimen extends BaseDocument{


	@Transient
    public static final String SEQUENCE_NAME = "regimen_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String regimenName;
	
	private List<TreatmentLinking> treatmentList;
	
	private Boolean isactive = Boolean.TRUE;
}
