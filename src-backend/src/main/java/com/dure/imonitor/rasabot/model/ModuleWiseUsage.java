package com.dure.imonitor.rasabot.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "moduleWiseUsage")
public class ModuleWiseUsage extends BaseDocument {
	@Transient
    public static final String SEQUENCE_NAME = "modulewiseusage_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String channel;

	@NotNull
	private String module;
	
	@NotNull
	private String submodule;
	
	private Long userId;
	
	@NotBlank
    @Size(max = 20)
    @Indexed
	private String communityId;
	
}
