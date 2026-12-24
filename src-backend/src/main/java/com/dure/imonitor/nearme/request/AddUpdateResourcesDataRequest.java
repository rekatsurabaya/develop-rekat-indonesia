package com.dure.imonitor.nearme.request;
import java.util.ArrayList;
import java.util.List;

import com.dure.imonitor.nearme.pojo.ResourceButton;

import lombok.Data;

@Data
public class AddUpdateResourcesDataRequest {
	private Long id;
	private String title;
	private String url;
	private String type;
	private String category;
	private String communityId;
	private String desc;
	private String shortDesc;
	private Boolean isActive=Boolean.TRUE;
	private Object infographics;
	private Boolean isPinned = Boolean.FALSE;
	private String phoneNumber;
	private String whatsappUrl;
	private List<ResourceButton> buttons = new ArrayList<>();



}
