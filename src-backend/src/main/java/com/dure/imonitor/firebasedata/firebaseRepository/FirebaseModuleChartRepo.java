package com.dure.imonitor.firebasedata.firebaseRepository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseModuleChart;

public interface FirebaseModuleChartRepo extends MongoRepository<FirebaseModuleChart,Long> {

	boolean existsByCommunityId(String id);

	void deleteByCommunityId(String id);

	FirebaseModuleChart findByCommunityId(String communityId);

}
