package com.dure.imonitor.cases.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;
import net.sf.json.JSONArray;

@Data
@ToString
@Document(collection = "bulkSupportCategory")
public class BulkSupportCategory extends BaseDocument{

	@Id
	@Indexed(unique = true)
	private Object id;
	
	
	@NotBlank
    @Size(max = 20)	
    @Indexed
	@Field("case_id")
	private long caseId;
	
	@NotBlank
    @Size(max = 20)
	@Indexed
	private String type ;
	
	private JSONArray json_;
}
