package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.MasterAvatar;


@Repository
public interface MasterAvatarRepository extends MongoRepository<MasterAvatar,Long>{

	MasterAvatar findByCommunityIdAndNameOfAvatar(String communityId, String nameOfAvatar);
	
	boolean existsByCommunityIdAndNameOfAvatar(String communityId, String nameOfAvatar);

	boolean existsByIdAndCommunityId(Long id, String communityId);

	List<MasterAvatar> findByCommunityIdAndIsactive(String communityId, Boolean isactive);

	List<MasterAvatar> findByCommunityIdAndNameOfAvatarAndIsactive(String communityId, String nameOfAvatar, Boolean isactive);

	boolean existsByCommunityId(String globalCommunityId);

	List<MasterAvatar> findByCommunityIdAndIsactive(String communityId, Integer languageId,
			boolean b);
}