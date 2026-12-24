package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.ReportedUsers;

@Repository
public interface ReportedUsersRepository extends MongoRepository<ReportedUsers,Long> {
	
	ReportedUsers findByCommunityIdAndUserId(String communityId,Long userId);

	List<ReportedUsers> findByCommunityId(String communityId);

}
