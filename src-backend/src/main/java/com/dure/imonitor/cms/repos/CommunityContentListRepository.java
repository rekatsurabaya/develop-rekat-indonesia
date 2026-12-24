package com.dure.imonitor.cms.repos;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.cms.model.CommunityContentList;

@Repository
public interface CommunityContentListRepository extends MongoRepository <CommunityContentList,Long> {

	boolean existsByCommunityId(String communityId);

	CommunityContentList findByCommunityId(String communityId);

}
