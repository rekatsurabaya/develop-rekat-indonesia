package com.dure.imonitor.firebasedata.firebaseRepository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotChitchatCount;

public interface FirebasebotchitchatRepo extends MongoRepository<FirebaseBotChitchatCount,Long>{

	void deleteByCommunityId(String id);

	boolean existsByCommunityId(String id);

	FirebaseBotChitchatCount findByCommunityId(String communityId);

}
