package com.dure.imonitor.cms.controller;

import com.dure.imonitor.cms.model.ContentData;

import lombok.Data;

@Data
public class GetLatestContentResponse {

	private ContentData contentData;

	public GetLatestContentResponse(ContentData contentData) {
		super();
		this.contentData = contentData;
	}

	public GetLatestContentResponse() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
}
