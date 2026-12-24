package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.ForumChat;

@Repository
public interface ForumChatRepository extends MongoRepository<ForumChat,Long>{

	ForumChat findByCommunityIdAndGroupName(String communityId, String groupName);
	
	boolean existsByCommunityIdAndGroupName(String communityId, String groupName);

	boolean existsByIdAndCommunityId(Long id, String communityId);

	List<ForumChat> findByCommunityIdAndIsactive(String communityId, Boolean isactive);

	boolean existsByCommunityIdAndGroupNameAndLanguageId(String communityId, String groupName, Integer languageId);

	boolean existsByIdAndCommunityIdAndLanguageId(Long id, String communityId, Integer languageId);

	List<ForumChat> findByCommunityIdAndLanguageIdAndIsactive(String communityId, Integer languageId, Boolean isactive);

	boolean existsByCommunityId(String globalCommunityId);

	boolean existsByCommunityIdAndLanguageId(String communityId, Integer languageId);

	List<ForumChat> findByCommunityIdAndLanguageId(String communityId, Integer languageId);

	List<ForumChat> findByCommunityId(String communityId);

	List<ForumChat> findByCommunityIdAndIsModeratorRequired(String communityId, Boolean forumChatApproval);

	List<ForumChat> findByCommunityIdAndIsactiveTrue(String communityId);

	List<ForumChat> findByCommunityIdAndIsModeratorRequiredAndIsactiveTrue(String communityId, Boolean true1);

	boolean existsByCommunityIdAndIdAndIsactiveTrue(String communityId, Long groupId);

	ForumChat findByCommunityIdAndId(String communityId, Long groupId);
	
}
