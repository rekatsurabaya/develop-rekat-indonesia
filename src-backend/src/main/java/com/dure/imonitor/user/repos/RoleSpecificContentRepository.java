package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.RoleSpecificContent;

@Repository
public interface RoleSpecificContentRepository extends MongoRepository<RoleSpecificContent,Long> {
	
	

	Boolean existsByCommunityIdAndRoleId(String communityId, Long roleId);

	RoleSpecificContent findByCommunityId(String communityId);

	RoleSpecificContent findByRoleIdAndCommunityId(Long roleId, String communityId);
}
