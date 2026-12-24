package com.dure.imonitor.user.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.user.model.UserChatHistory;

public interface UserChatHistoryRepository  extends MongoRepository<UserChatHistory, Long>  {

	boolean existsByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserId(String communityId, Long msgSenderUserId, Long msgRecieverUserId);

	boolean existsByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserId(Long id, String communityId,
			Long msgSenderUserId, Long msgRecieverUserId);

	UserChatHistory findByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserId(Long id, String communityId,
			Long msgSenderUserId, Long msgRecieverUserId);

	boolean existsByMsgRecieverUserId(Long msgRecieverUserId);

	List<UserChatHistory> findByMsgRecieverUserIdAndCommunityId(Long msgRecieverUserId, String communityId);

	UserChatHistory findByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserId(String communityId, Long msgSenderUserId,
			Long msgRecieverUserId);

	List<UserChatHistory> findByCommunityId(String communityId);

	List<UserChatHistory> findByCommunityIdAndMsgRecieverUserId(String communityId, Long userId);

	boolean existsByCommunityIdAndMsgSenderUserIdAndGroupIdAndType(String communityId, Long msgSenderUserId,
			Long groupId, String type);

	boolean existsByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndTypeAndGroupId(Long id, String communityId,
			Long msgSenderUserId, Long msgRecieverUserId, String type, Long groupId);

	UserChatHistory findByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndTypeAndGroupId(Long id,
			String communityId, Long msgSenderUserId, Long msgRecieverUserId, String type, Long groupId);

	UserChatHistory findByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndGroupId(String communityId,
			Long msgSenderUserId, Long long1, Long groupId);

	boolean existsByCommunityIdAndMsgRecieverUserIdAndGroupIdAndType(String communityId, Long userId, Long key,
			String string);

	List<UserChatHistory> findByCommunityIdAndMsgRecieverUserIdAndGroupIdAndType(String communityId, Long userId, Long key,
			String type);

	boolean existsByCommunityIdAndMsgRecieverUserIdAndTypeAndGroupId(String communityId,
			Long msgRecieverUserId, String type, Long groupId);

	List<UserChatHistory> findByCommunityIdAndMsgRecieverUserIdAndTypeAndGroupId(String communityId,
			Long msgRecieverUserId, String type, Long groupId);

	boolean existsByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(String communityId, Long msgSenderUserId,
			Long msgRecieverUserId,String type);

	UserChatHistory findByCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(String communityId,
			Long msgSenderUserId, Long msgRecieverUserId, String type);

	boolean existsByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(Long id, String communityId,
			Long msgSenderUserId, Long msgRecieverUserId, String type);

	UserChatHistory findByIdAndCommunityIdAndMsgSenderUserIdAndMsgRecieverUserIdAndType(Long id, String communityId,
			Long msgSenderUserId, Long msgRecieverUserId, String type);

	boolean existsByMsgRecieverUserIdAndCommunityIdAndType(Long msgRecieverUserId, String communityId, String type);

	List<UserChatHistory> findByMsgRecieverUserIdAndCommunityIdAndType(Long msgRecieverUserId, String communityId,
			String type);

	List<UserChatHistory> findByCommunityIdAndMsgRecieverUserIdOrderByLastModifiedDateDesc(String communityId,
			Long userId);

	List<UserChatHistory> findByCommunityIdAndMsgRecieverUserIdAndTypeOrderByLastModifiedDateDesc(String communityId,
			Long userId, String chatType);

	List<UserChatHistory> findByTypeNotIn(List<String> removeChatTypeList);

}
