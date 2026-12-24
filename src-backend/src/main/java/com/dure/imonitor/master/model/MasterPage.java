package com.dure.imonitor.master.model;

import java.util.ArrayList;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.master.pojo.Chart;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@AllArgsConstructor
@Document(collection = "master_page")
public class MasterPage {
	
	@Id
	private Integer id;
	
	private String pagename;
	
	private ArrayList<Chart> charts;
	
	private Boolean isactive;

}
