package com.dure.imonitor.firebasedata.firebaseRepository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseUserUsageCount;
@Repository
public interface FirebaseUserUsageCountRepo extends MongoRepository<FirebaseUserUsageCount,Long> {

	boolean existsByCommunityId(String id);

	void deleteByCommunityId(String id);

	FirebaseUserUsageCount findByCommunityId(String communityId);

}
