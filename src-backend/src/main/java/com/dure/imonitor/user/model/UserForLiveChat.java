package com.dure.imonitor.user.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.atlassian.util.concurrent.NotNull;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.LiveUserDetails;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection="livechat_users")
@AllArgsConstructor
@NoArgsConstructor
public class UserForLiveChat extends BaseDocument{
	@Transient
	public static final String SEQUENCE_NAME_ID = "livechat_sequence";
	@Id
	private Long id;
	@NotNull
	private String communityId;
	
	private List<LiveUserDetails> usersList;
	

}
