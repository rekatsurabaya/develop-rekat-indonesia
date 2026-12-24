package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.LiveChatDetails;

@Repository
public interface LiveChatDetailsRepository extends MongoRepository<LiveChatDetails, Integer>{

	public boolean existsByCommunityId(String communityId);

	 List<LiveChatDetails> findByCommunityId(String communityId);

	public LiveChatDetails findByCommunityIdAndId(String communityId, Long chatId);

	public List<LiveChatDetails> findByCommunityIdAndUserIdAndStatus(String communityId,Long userId,String status);

}
