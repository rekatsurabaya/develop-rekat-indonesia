package com.dure.imonitor.community.pojo;

import java.util.ArrayList;

import lombok.Data;

@Data
public class Page {
		
	private int pageid;
	
	private String pagename;
	
	private ArrayList<Chart> charts;
	
	

}
