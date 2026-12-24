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
@Document(collection = "poll_replied")
public class PollResponse {

	@Transient
	public static final String SEQUENCE_NAME = "poll_replied_sequence";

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
	private Long pollId;
	
	private String pollName;
	
	private Map<Long, String> options; 

	private Long selectedOption;
	
	private Long userId;
	
	private Date dateReplied;
	
	private Long createdById;

	private Date createdDate;
	
	private Date endDate;

	public PollResponse(Long id, @NotBlank @Size(max = 20) String communityId, @NotNull Long forumId, @NotNull Long pollId,String pollName, Map<Long,String> options,
			Long selectedOption,Long userId, Date dateReplied, Long createdById, Date createdDate, Date endDate) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.forumId=forumId;
		this.pollId= pollId;
		this.pollName = pollName;
		this.options = options;
		this.selectedOption = selectedOption;
		this.userId= userId;
		this.dateReplied = dateReplied;
		this.createdById=createdById;
		this.createdDate=createdDate;
		this.endDate=endDate;
	}
	
	

}
