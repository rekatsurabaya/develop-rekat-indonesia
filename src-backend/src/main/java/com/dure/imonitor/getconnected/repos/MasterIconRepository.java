package com.dure.imonitor.getconnected.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.getconnected.model.MasterIcon;

@Repository
public interface MasterIconRepository extends MongoRepository<MasterIcon,Long>{

	boolean existsByCommunityIdAndIconName(String communityId, String iconName);

	boolean existsByIdAndCommunityId(Long id, String communityId);

	List<MasterIcon> findByCommunityIdAndIsactive(String communityId,Boolean flag);
}
