package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserForLiveChat;

@Repository
public interface UserForLiveChatRepository extends MongoRepository<UserForLiveChat, Integer>{

	public boolean existsByCommunityId(String communityId);

	public UserForLiveChat findByCommunityId(String communityId);

	public UserForLiveChat findByCommunityIdAndUsersList_IsActiveIsTrue(String communityId);

}
