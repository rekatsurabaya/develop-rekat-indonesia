package com.dure.imonitor.legend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Document(collection="master_legends")
public class LegendModel {
	
	@Transient
	public static final String SEQUENCE_NAME = "master_legend_sequence";
 
	 @Id	
     @Indexed(unique=true)
	private Long id;
	private String locationLevel;
	private Integer rangeFrom;
	private Integer rangeTo;
	private String colour;
	private String label;
	public LegendModel(long id, String locationlevel2, String colour2, Integer rangeFrom2,
			Integer rangeTo2,String label) {
		
		this.id=id;
		this.locationLevel=locationlevel2;
		this.colour=colour2;
		this.rangeFrom=rangeFrom2;
		this.rangeTo=rangeTo2;
		this.label=label;
		
		
	}
	
}
