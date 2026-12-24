package com.dure.imonitor.getconnected.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.model.User;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "forum_chatGroupUsers")
public class ForumChatGroupUsers extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "forum_chat_group_users_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@NotNull
	private Long forumchatid;
	
	@NotNull
	private Long groupCreatedBy;
	
	@NotNull
	private List<User> forumChatGroupUsers;
	
	public ForumChatGroupUsers(Long id, String communityId, Long forumchatid, Long groupCreatedBy,List<User> forumChatGroupUsers, Date createdDate,Date lastModifiedDate) {
		this.id = id;
		this.communityId = communityId;
		this.forumchatid = forumchatid;
		this.groupCreatedBy = groupCreatedBy;
		this.forumChatGroupUsers = forumChatGroupUsers;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		
	}

}

