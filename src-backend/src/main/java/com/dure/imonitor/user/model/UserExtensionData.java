package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.json.JSONObject;

@Data
@Document(collection = "user_extensionData")
@AllArgsConstructor
@NoArgsConstructor
public class UserExtensionData extends BaseDocument {

	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "userextensiondata_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private Long userId;
	
	private String socialUID;
	
	private String communityId;
	
	private JSONObject extensionData;
	
	private Boolean isactive;
	
}
