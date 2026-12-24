package com.dure.imonitor.master.pojo;

import java.util.List;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
public class Section {
	
	@Transient
	public static final String SEQUENCE_NAME = "Section_sequence";

	private long sectionid;
	private String sectionname;
	private List<ChartName> chartname;
	private Boolean isactive;
}
