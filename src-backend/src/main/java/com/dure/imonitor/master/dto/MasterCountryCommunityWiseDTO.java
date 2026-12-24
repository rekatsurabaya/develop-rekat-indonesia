package com.dure.imonitor.master.dto;

import java.util.Date;

import com.dure.imonitor.core.constants.Constants;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class MasterCountryCommunityWiseDTO{

	

	//private Long id;

	//private String communityType;

	//private Boolean isactive;
	
	private Long id;
	private String countryname;
	private String countryisocode;
	private @NotNull String communityId;
	
	private Long countryid;
	
	
	private Long levelId;
	private Boolean isactive;
	private JSONArray countryaliasname;
	
	private String countryisocode2;
	
	private String userName;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;


	public MasterCountryCommunityWiseDTO(Long id, String countryname, String countryisocode ,@NotNull String communityId, Long countryid,Long levelId, Boolean isactive, JSONArray countryaliasname,
			String countryisocode2,String userName,Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.countryid = countryid;
		this.countryisocode = countryisocode;
		this.countryname = countryname;
		this.levelId = levelId;
		this.countryaliasname = countryaliasname;
		this.isactive = isactive;
		this.countryisocode2 = countryisocode2;
		this.userName = userName;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}
	
	public MasterCountryCommunityWiseDTO() {
		
	}
}