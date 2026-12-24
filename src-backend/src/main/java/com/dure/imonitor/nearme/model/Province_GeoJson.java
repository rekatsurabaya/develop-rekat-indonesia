package com.dure.imonitor.nearme.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection="province_geojson")
public class Province_GeoJson {
	
	@Transient
    public static final String SEQUENCE_NAME = "province_geojson_sequence";
	@Id
	@Indexed(unique = true)
	private long id;
	
	@NotBlank
	@NotNull
	@Size(max = 20)
	private String communityId;
	
	
	private String country;
	
	private String district;
	
	@NotNull
	private String geojsonpath;
	
}
