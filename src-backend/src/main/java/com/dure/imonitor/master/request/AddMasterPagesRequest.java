package com.dure.imonitor.master.request;

import java.util.List;

import com.dure.imonitor.master.pojo.Section;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddMasterPagesRequest {
	
	private Boolean isactive;
	private String pagename;
	private List<Section> sectiondetails;	
	
}
