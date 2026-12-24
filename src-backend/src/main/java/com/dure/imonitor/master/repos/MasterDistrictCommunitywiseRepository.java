package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterDistrictCommunitywise;

@Repository
public interface MasterDistrictCommunitywiseRepository extends MongoRepository <MasterDistrictCommunitywise,Long>{

	List<MasterDistrictCommunitywise> findByCountryidAndProvinceidAndIsActive(Long countryId, Long provinceid,
			boolean isActive);
	
	List<MasterDistrictCommunitywise> findByCommunityIdAndProvinceidAndIsActive(String communityId, Long provinceid,
			boolean isActive);

	boolean existsByCommunityIdAndProvinceid(String communityId, Long provinceid);
//	boolean existsById(Long id);
//
//	boolean existsByid(Long id);

	//boolean existsById(int intValue);

	List<MasterDistrictCommunitywise> findByCommunityIdAndCountryidAndProvinceid(String communityId, Long countryId,
			Long provinceId);

	
	List<MasterDistrictCommunitywise> findByCommunityIdAndCountryidAndProvinceidAndIsActive(String communityId,
			Long countryId, Long provinceId, boolean b);

	MasterDistrictCommunitywise findByCommunityIdAndDistrictname(String communityId, String districtName);

	MasterDistrictCommunitywise findByCommunityIdAndDistrictnameAndProvinceid(String communityId, String districtName, Long provinceId);

	boolean existsByCommunityIdAndCountryidAndProvinceidAndDistrictid(String communityId, Long countryid,
			Long provinceid, Long districtid);

	List<MasterDistrictCommunitywise> findByCommunityIdAndLevelIdAndIsActive(String communityId, Integer levelId,
			boolean b);

	MasterDistrictCommunitywise findByDistrictisocodeAndCommunityId(String districtisocode, String communityId);

	MasterDistrictCommunitywise findByIdAndDistrictisocodeAndCommunityId(Long id, String districtisocode,
			String communityId);

}