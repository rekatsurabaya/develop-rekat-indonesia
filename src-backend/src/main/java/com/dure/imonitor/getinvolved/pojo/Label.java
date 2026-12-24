package com.dure.imonitor.getinvolved.pojo;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Label {
	@Transient
	public static final String SEQUENCE_NAME_LABLEID = "label_id_sequence";
	   private Long lableId;
	   
	   private String lableName;
	   
	   private Boolean isActive;
}
