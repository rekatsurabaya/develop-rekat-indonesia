package com.dure.imonitor.master.dto;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;

import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class MasterProvinceCommunityWiseDTO extends BaseDTO {

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String provincename;

	private Long provinceid;
	private String provinceisocode;
	private String communityId;

	private Long countryid;
	private String countryName;
	private Integer levelId;
	
	private Boolean isActive = Boolean.TRUE;
	
	private JSONArray provincealiasname;
	
	private String provinceisocode2;
	
	private String userName;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date createdDate;
	
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date lastModifiedDate;
	
	public MasterProvinceCommunityWiseDTO(Long id,String provincename,Long provinceid,String provinceisocode,String communityId,Long countryid,String countryName,Integer levelId,Boolean isActive,JSONArray provincealiasname,
			String userName,Date createdDate,Date lastModifiedDate) {
		
		this.id=id;

		
	 this.provincename=provincename;

	 this.provinceid=provinceid;
	 this.provinceisocode=provinceisocode;
	 this.communityId=communityId;

	 this.countryid=countryid;
	 this.countryName = countryName;
	 this.levelId=levelId;
		
	 this.isActive = isActive;
		
	 this.provincealiasname=provincealiasname;
	 this.userName = userName;
	 this.createdDate = createdDate;
	 this.lastModifiedDate = lastModifiedDate;
	}
	public MasterProvinceCommunityWiseDTO() {}

}
