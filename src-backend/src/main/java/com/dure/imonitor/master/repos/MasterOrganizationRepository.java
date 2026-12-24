package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterOrganization;

@Repository
public interface MasterOrganizationRepository extends MongoRepository<MasterOrganization,Long>{

	boolean existsByCommunityIdAndName(String communityId, String lowerCase);

	List<MasterOrganization> findByCommunityId(String communityId);

	List<MasterOrganization> findByCommunityIdAndNameAndIsActiveTrue(String communityId, String name);
	
}
