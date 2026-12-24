package com.dure.imonitor.master.model;

import java.util.ArrayList;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Document(collection = "master_provider")
public class MasterProvider {
	
	@Id
	private Integer id;
	
	private String channelname;
	
	private String providername;
	
	private ArrayList<String> setupkeys;
	
	private Boolean isactive;

	
}
