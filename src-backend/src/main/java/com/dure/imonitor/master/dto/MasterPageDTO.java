package com.dure.imonitor.master.dto;

import java.util.ArrayList;

import com.dure.imonitor.master.pojo.Chart;

import lombok.AllArgsConstructor;
import lombok.Data;



@Data
@AllArgsConstructor
public class MasterPageDTO {
	
    private Integer id;
	
	private String pagename;
	
	private ArrayList<Chart> chart;
	
	private Boolean isactive;

}
