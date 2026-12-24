package com.dure.imonitor.nearme.response;

import java.util.ArrayList;
import java.util.List;

import com.dure.imonitor.nearme.model.Resources;
import com.dure.imonitor.nearme.pojo.ResourceButton;

import lombok.Data;

@Data
public class ResourceResponse {

    private Long id;
    private String title;
    private String url;
    private String type;
    private String category;
    private String desc;
    private String shortDesc;
    private String communityId;
    private Boolean isActive;
    private Object infographics;
    private Boolean isPinned;

    private boolean bookmarked; // NEW FIELD
    
    private Long sequence;
    
    private String phoneNumber;
		
    private String whatsappUrl;
    
	private List<ResourceButton> buttons= new ArrayList<>();


    // constructor to map from Resources
    public ResourceResponse(Resources resource, boolean bookmarked) {
        this.id = resource.getId();
        this.title = resource.getTitle();
        this.url = resource.getUrl();
        this.type = resource.getType();
        this.category = resource.getCategory();
        this.desc = resource.getDesc();
        this.shortDesc = resource.getShortDesc();
        this.communityId = resource.getCommunityId();
        this.isActive = resource.getIsActive();
        this.infographics = resource.getInfographics();
        this.bookmarked = bookmarked;
        this.isPinned = resource.getIsPinned();
        this.sequence = resource.getSequence();
        this.phoneNumber = resource.getPhoneNumber();
        this.whatsappUrl = resource.getWhatsappUrl();
        this.buttons = resource.getButtons();
    }

    // getters/setters
}
