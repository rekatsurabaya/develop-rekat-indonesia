package com.dure.imonitor.user.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserExtensionData;

@Repository
public interface UserExtensionRepository extends MongoRepository<UserExtensionData,Long>{

	boolean existsByUserIdAndCommunityId(Long userId, String communityId);

	boolean existsBySocialUIDAndCommunityId(String socialUID, String communityId);

	UserExtensionData findByUserIdAndCommunityId(Long userId, String communityId);

}
