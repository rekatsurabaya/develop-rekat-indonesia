package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.community.model.CommunityRegimenLinking;

public interface CommunityRegimenLinkingRepository extends MongoRepository<CommunityRegimenLinking, Long>{

	boolean existsByCommunityIdAndRegimenId(String communityId, Long regimenId);

	CommunityRegimenLinking findByCommunityIdAndRegimenId(String communityId, Long regimenId);

	boolean existsByCommunityId(String communityId);

	List<CommunityRegimenLinking> findByCommunityId(String communityId);

}
