package com.dure.imonitor.rasabot.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.rasabot.model.RasaConversations;

public interface RasaConversationsRepository extends MongoRepository<RasaConversations, Long>{

	List<RasaConversations> findBySenderId(String userId);

	boolean existsByCommunityId(String communityId);

	List<RasaConversations> findByCommunityId(String communityId);

	
	
	
}