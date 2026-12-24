package com.dure.imonitor.community.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.HybridLocationComponent;

@Repository
public interface HybridLocationComponentRepository extends MongoRepository<HybridLocationComponent,String> {

	List<HybridLocationComponent> findByCommunityIdAndIsActiveTrue(String communityId);

	List<HybridLocationComponent> findByIdAndCommunityIdAndIsActiveTrue(Long id, String communityId);

	List<HybridLocationComponent> findByCommunityIdAndLocationFilters_ProvinceInAndLocationFilters_DistrictInAndIsActiveTrue(
			String communityId, String provinceName, String districtName);

	Boolean existsByCommunityId(String communityid);

}
