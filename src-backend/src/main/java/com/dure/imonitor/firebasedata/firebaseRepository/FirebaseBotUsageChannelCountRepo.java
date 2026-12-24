package com.dure.imonitor.firebasedata.firebaseRepository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseBotUsageChannelCount;
@Repository
public interface FirebaseBotUsageChannelCountRepo extends MongoRepository<FirebaseBotUsageChannelCount,Long>{

	boolean existsByCommunityId(String id);

	void deleteByCommunityId(String id);

	FirebaseBotUsageChannelCount findByCommunityId(String communityId);

}
