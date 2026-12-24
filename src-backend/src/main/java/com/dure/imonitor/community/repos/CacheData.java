package com.dure.imonitor.community.repos;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONObject;

@Data
@ToString
@Document(collection = "cache_data")
public class CacheData {
	@Id
	@Indexed(unique = true)
	private long id;
	private String key;
	private String keyIdentifier;
	private JSONObject data;
	

}
