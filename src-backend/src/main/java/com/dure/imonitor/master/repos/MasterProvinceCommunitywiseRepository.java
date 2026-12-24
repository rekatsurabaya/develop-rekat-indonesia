package com.dure.imonitor.master.repos;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.master.model.MasterProvinceCommunitywise;

@Repository
public interface MasterProvinceCommunitywiseRepository extends MongoRepository <MasterProvinceCommunitywise,Long>{
//	List<MasterProvinceCommunitywise> findByCountryid(Long countryId);

	List<MasterProvinceCommunitywise> findByCommunityIdAndLevelIdAndProvinceisocode(String communityId,int levelId,String provinceisocode);
//	List<MasterProvinceCommunitywise> findByIdIn(List<Long> provinceId);
//
//	List<MasterProvinceCommunitywise> findByProvinceidIn(List<Long> provinceId);
//
//
//	List<MasterProvinceCommunitywise> findByCountryidAndIsActive(Long countryId, boolean b);

	

	boolean existsByCommunityIdAndProvinceisocode(String communityId, String provinceisocode);



	


	List<MasterProvinceCommunitywise> findByCommunityIdAndCountryidAndLevelId(String communityId, Long countryId,
			int levelId);



	List<MasterProvinceCommunitywise> findByCountryidAndIsActive(Long countryId, boolean b);



	List<MasterProvinceCommunitywise> findByCommunityIdAndCountryidAndIsActive(String communityId, Long countryid,
			boolean b);



	MasterProvinceCommunitywise findByCommunityIdAndProvincename(String communityId, String provinceDataKeys);



	List<MasterProvinceCommunitywise> findByCommunityIdAndCountryidAndLevelIdAndIsActive(String communityId,
			Long countryId, int levelId, boolean b, Sort sort);



	MasterProvinceCommunitywise findByProvincealiasnameIn(String province);



	MasterProvinceCommunitywise findByProvincename(String province);



	MasterProvinceCommunitywise findByCommunityIdAndProvincealiasnameInAndIsActiveTrue(String communityId,String province);



	MasterProvinceCommunitywise findByCommunityIdAndProvincenameAndIsActiveTrue(String communityId,String province);



	boolean existsByCommunityIdAndCountryidAndProvinceid(String communityId, Long countryid, Long provinceid);



	List<MasterProvinceCommunitywise> findByCommunityIdAndLevelIdAndIsActive(String communityId, int levelId, boolean b,
			Sort sort);



	MasterProvinceCommunitywise findByProvinceisocodeAndCommunityId(String provinceisocode,String communityId);



	MasterProvinceCommunitywise findByIdAndProvinceisocodeAndCommunityId(Long id, String provinceisocode,
			String communityId);




}
