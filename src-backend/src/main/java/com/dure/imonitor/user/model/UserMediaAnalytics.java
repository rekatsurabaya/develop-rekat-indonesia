package com.dure.imonitor.user.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;


@Data
@Document(collection = "user_media_Analytics")
public class UserMediaAnalytics {

	
	@Id
	@Indexed(unique = true)
	private Long userId;
	
    private String videoId;
    
    private String title;
    
    private String communityId;
    
    private String videoLink;
    
    private Long totalClicksCount;
    
    private Long uniqueClicksCount;
    
    private Date startDate;
    
    private Date endDate;
}


