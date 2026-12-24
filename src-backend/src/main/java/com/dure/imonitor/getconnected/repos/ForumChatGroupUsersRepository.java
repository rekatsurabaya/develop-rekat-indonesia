package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.ForumChatGroupUsers;


@Repository
public interface ForumChatGroupUsersRepository extends MongoRepository<ForumChatGroupUsers,Long>{

	ForumChatGroupUsers findByCommunityIdAndForumchatid(String communityId, Long forumchatid);
	
	boolean existsByCommunityIdAndForumchatid(String communityId, Long forumchatid);

	boolean existsByIdAndCommunityId(Long id, String communityId);

	List<ForumChatGroupUsers> findByCommunityId(String communityId);
	
}

