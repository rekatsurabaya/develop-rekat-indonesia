package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityChannelLinking;

@Repository
public interface CommunityChannelLinkingRepository extends MongoRepository <CommunityChannelLinking,Long>  {

	boolean existsByCommunityId(String communityId);

	CommunityChannelLinking findByCommunityId(String communityId);
	
	List<CommunityChannelLinking> findByIsActiveIsTrueAndIsBotEnabledIsTrue();
}
