package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.CommunityRegion;


@Repository
public interface CommunityRegionRepository extends MongoRepository<CommunityRegion, Long>{

	List<CommunityRegion> findByCommunityIdAndIsactive(String communityId,Boolean isactive);
	
	CommunityRegion findByIdAndIsactive(Long id,Boolean isactive);

	CommunityRegion findByIdAndIsactiveIsTrue(Long id);
	
	CommunityRegion findByCommunityId(String communityId);

}
