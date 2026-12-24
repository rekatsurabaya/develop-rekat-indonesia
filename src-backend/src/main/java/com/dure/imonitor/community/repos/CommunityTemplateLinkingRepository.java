package com.dure.imonitor.community.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityTemplateLinking;

@Repository
public interface CommunityTemplateLinkingRepository extends MongoRepository <CommunityTemplateLinking,Long> {

	boolean existsByCommunityId(String communityId);

	CommunityTemplateLinking findByCommunityId(String communityId);

}
