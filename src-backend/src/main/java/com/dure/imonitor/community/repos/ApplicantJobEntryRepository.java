package com.dure.imonitor.community.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.community.model.ApplicantJobEntry;

@Repository
public interface ApplicantJobEntryRepository extends MongoRepository<ApplicantJobEntry, Long>{

	boolean existsByCommunityIdAndUserIdAndRegimenIdAndIsactiveTrue(String communityId, Long userId, Long regimenId);

	boolean existsByCommunityIdAndUserIdAndIsactiveTrue(String communityId, Long userId);

	ApplicantJobEntry findByCommunityIdAndUserIdAndIsactiveTrue(String communityId, Long userId);

	boolean existsByCommunityIdAndSocialUIDAndIsactiveTrue(String communityId, String socialUID);

	ApplicantJobEntry findByCommunityIdAndSocialUIDAndIsactiveTrue(String communityId, String socialUID);

	//List<ApplicantJobEntry> findByCommunityIdAndIsactiveTrue(String communityId);
	
	Page<ApplicantJobEntry> findByCommunityIdAndIsactiveTrue(String communityId, Pageable pageable);

	boolean existsByCommunityIdAndSocialUIDAndUserIdAndIsactiveTrue(String communityId, String socialUID, Long userId);

	ApplicantJobEntry findByCommunityIdAndSocialUIDAndUserIdAndIsactiveTrue(String communityId, String socialUID,
			Long userId);

}
