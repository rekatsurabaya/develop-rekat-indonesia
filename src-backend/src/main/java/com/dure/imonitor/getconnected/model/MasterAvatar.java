package com.dure.imonitor.getconnected.model;

import java.util.Date;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.getconnected.dto.MasterAvatarDTO;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;


@Data
@Document(collection = "master_avatar")
public class MasterAvatar extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "master_avatar_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	
	@NotNull
	private String nameOfAvatar;
	
	@NotNull
	private String urlOfImage;
	
	private Boolean isactive = Boolean.TRUE;
	
	public MasterAvatarDTO getMasterAvatarDTO() {
		return new MasterAvatarDTO(id, communityId, nameOfAvatar, urlOfImage, isactive,createdDate, lastModifiedDate,
				createdBy, lastModifiedBy);
	}

	public MasterAvatar(Long id, String communityId, String nameOfAvatar,
			String urlOfImage, Boolean isactive,Date createdDate,Date lastModifiedDate) {
		
		this.id = id;
		this.communityId = communityId;
		this.nameOfAvatar = nameOfAvatar;
		this.urlOfImage = urlOfImage;
		this.isactive = isactive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
	}

	public MasterAvatar(Long id, @NotBlank @Size(max = 20) String communityId, @NotNull String nameOfAvatar,
			@NotNull String urlOfImage, Boolean isactive) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.nameOfAvatar = nameOfAvatar;
		this.urlOfImage = urlOfImage;
		this.isactive = isactive;
	}
	
	public MasterAvatar() {
		
	}
	
}
