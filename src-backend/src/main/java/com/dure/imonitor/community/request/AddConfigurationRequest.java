package com.dure.imonitor.community.request;

import java.util.ArrayList;

import com.dure.imonitor.community.pojo.Page;

import lombok.Data;

@Data
public class AddConfigurationRequest {
	
	private String communityId;
	
	private ArrayList<Page> pages;
		

}
