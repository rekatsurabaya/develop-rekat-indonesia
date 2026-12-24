package com.dure.imonitor.community.model;


import java.util.List;
import java.util.Map;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.master.model.CategoryType;
import com.dure.imonitor.user.pojo.ComponentList;
import com.dure.imonitor.user.pojo.MasterRoleType;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONObject;

@Data
@ToString
@Document(collection = "master_dataset")
public class MasterDataSet {
	
	
	@Transient
    public static final String SEQUENCE_NAME = "masterdataset_sequence";
	
	@Id
	private Integer id;
	
	private String defaultDataType;

	private Map<String,String> data;
	
	private List<JSONObject> avtaarList;
	
	private Integer languageid;
	
	private String locale;
	
	private String domain;
	
	private String page;
	
	private ComponentList componentList;
	
	private MasterRoleType masterRoleType;

	private List<CategoryType> typeList;
	

}
