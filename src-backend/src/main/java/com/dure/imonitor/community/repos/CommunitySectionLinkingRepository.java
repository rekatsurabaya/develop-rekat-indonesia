package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.CommunitySectionLinking;

public interface CommunitySectionLinkingRepository extends MongoRepository <CommunitySectionLinking,Long> {

	List<CommunitySectionLinking> findByIdAndCommunityId(Long id, String communityId);

	List<CommunitySectionLinking> findByCommunityIdAndIsActive(String communityId,Boolean isActive);

	boolean existsByCommunityId(String communityId);
	

}
