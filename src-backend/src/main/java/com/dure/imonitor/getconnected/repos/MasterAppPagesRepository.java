package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.MasterAppPages;


@Repository
public interface MasterAppPagesRepository extends MongoRepository<MasterAppPages,Long>{

	MasterAppPages findByCommunityIdAndAppPageName(String communityId, String appPageName);
	
	boolean existsByCommunityIdAndAppPageName(String communityId, String appPageName);

	boolean existsByIdAndCommunityId(Long id, String communityId);

	List<MasterAppPages> findByCommunityIdAndIsactive(String communityId, Boolean isactive);

	List<MasterAppPages> findByCommunityIdAndAppPageNameAndIsactive(String communityId, String appPageName, Boolean isactive);

	List<MasterAppPages> findByCommunityId(String communityId);
}
