package com.dure.imonitor.poll.model;

import java.util.Date;
import java.util.Map;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@Document(collection = "poll_data")
public class PollModel {

	@Transient
	public static final String SEQUENCE_NAME = "poll_data_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;
	
	@NotNull
	private Long forumId;

	@NotNull
	private String pollName;

	@NotNull
	private Map<Long, String> options;

	private Long createdById;

	private Date createdDate;
	
	private Date endDate;

	private Boolean isActive = Boolean.TRUE;
	
	public PollModel(long id, String communityId, long forumId, String pollName, Map<Long, String> options,
			Long createdById, Date createdDate, Date endDate) {
		this.id=id;
		this.communityId=communityId;
		this.forumId=forumId;
		this.pollName=pollName;
		this.options=options;
		this.createdById=createdById;
		this.createdDate=createdDate;
		this.endDate=endDate;
	}

//	public PollModel(Long id, String communityId,  String pollName, Map<Long, String> options,
//			Date endDate) {
//		this.id=id;
//		this.communityId=communityId;
//		this.pollName=pollName;
//		this.options=options;
//		this.endDate=endDate;
//	}
}
