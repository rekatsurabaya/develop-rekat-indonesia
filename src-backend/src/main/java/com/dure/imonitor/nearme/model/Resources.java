package com.dure.imonitor.nearme.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.pojo.ResourceButton;
import com.dure.imonitor.user.pojo.Location;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "resources")
@NoArgsConstructor
@AllArgsConstructor
public class Resources extends BaseDocument {
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	
	 @Transient
	 public static final String RESOURCE_SEQUENCE_GENERATOR = "resource_sequence";
	 
	private String title;
	
	private String url;
	
	private String type;
	
	private String category;
	
	private String desc;
	
	private String shortDesc;
	
	@NotNull
	private String communityId;
	
	private Boolean isActive;
	
	private Object infographics;
	
	private Boolean isPinned = Boolean.FALSE;
	
	private Long sequence;
	
	private String phoneNumber;
		
	private String whatsappUrl;
	
	private List<ResourceButton> buttons  = new ArrayList<>();

}
