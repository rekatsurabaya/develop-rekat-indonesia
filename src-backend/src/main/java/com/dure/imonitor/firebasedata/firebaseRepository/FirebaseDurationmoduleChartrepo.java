package com.dure.imonitor.firebasedata.firebaseRepository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.firebasedata.firebaseModel.FirebaseDurationModuleChart;
@Repository
public interface FirebaseDurationmoduleChartrepo extends  MongoRepository<FirebaseDurationModuleChart,Long> {


	boolean existsByCommunityId(String id);

	void deleteByCommunityId(String id);

	FirebaseDurationModuleChart findByCommunityId(String communityId);
	

}
