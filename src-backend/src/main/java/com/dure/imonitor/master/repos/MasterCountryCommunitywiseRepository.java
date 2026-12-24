package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterCountryCommunitywise;

@Repository
public interface MasterCountryCommunitywiseRepository extends MongoRepository <MasterCountryCommunitywise,Long> {


	
	List<MasterCountryCommunitywise> findByCommunityIdAndLevelIdAndCountryisocode(String communityId,int levelId,String countryisocode);
	List<MasterCountryCommunitywise> findByCommunityIdAndLevelId(String CommunityId,int LevelId);

	boolean existsByCommunityIdAndCountryisocode(String communityId, String countryisocode);
	List<MasterCountryCommunitywise> findByCommunityIdAndLevelIdAndIsActiveAndCountryidIn(String communityId, Integer level,
			boolean b, List<Long> countryIds);
	List<MasterCountryCommunitywise> findByCommunityIdAndLevelIdAndIsActive(String communityId, Integer level, boolean b);
	
	MasterCountryCommunitywise findByCommunityIdAndCountryname(String communityId, String countryDataKeys);
	MasterCountryCommunitywise findByCountryname(String country);
	MasterCountryCommunitywise findByCountryaliasnameIn(String country);
	MasterCountryCommunitywise findByCommunityIdAndCountryaliasnameInAndIsActiveTrue(String communityId, String country);
	MasterCountryCommunitywise findByCommunityIdAndCountrynameAndIsActiveTrue(String communityId, String country);
	boolean existsByCommunityIdAndCountryid(String communityId, Long countryid);
	MasterCountryCommunitywise findByCountryidAndCommunityId(Long countryid, String communityId);
	MasterCountryCommunitywise findByCountryid(Long countryid);
	List<MasterCountryCommunitywise> findByCommunityIdAndLevelIdAndIsActive(String communityId, int levelId, boolean b,Sort by);
	


}

