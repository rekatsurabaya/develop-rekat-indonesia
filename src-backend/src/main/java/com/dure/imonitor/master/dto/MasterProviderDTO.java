package com.dure.imonitor.master.dto;

import java.util.ArrayList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MasterProviderDTO {
	
	private Integer id;
	
	private String channelname;
	
	private String providername;
	
	private ArrayList<String> setupkeys;
	
	private Boolean isactive;
	

}
