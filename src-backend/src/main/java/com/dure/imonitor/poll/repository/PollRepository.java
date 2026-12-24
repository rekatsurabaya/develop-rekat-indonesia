package com.dure.imonitor.poll.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.poll.model.PollModel;

@Repository
public interface PollRepository extends MongoRepository<PollModel, Long> {

	Boolean existsByCommunityIdAndForumIdAndId(String CommunityId, Long forumId, Long id);
	
	Boolean existsByCreatedById(Long createdById);
	
	List<PollModel> findByCommunityId(String communityId);
	
	List<PollModel> findByCommunityIdAndForumId(String communityId, Long forumId);

	List<PollModel> findByCommunityIdAndForumIdAndIsActive(String communityId, Long forumId, Boolean isActive);

}
