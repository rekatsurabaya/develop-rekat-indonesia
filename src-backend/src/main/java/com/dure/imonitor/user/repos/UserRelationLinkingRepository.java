package com.dure.imonitor.user.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserRelationLinking;

@Repository
public interface UserRelationLinkingRepository extends MongoRepository<UserRelationLinking, Long>{

	boolean existsByParentUserId(Long userId);

	boolean existsByParentSocialUID(String socialUID);

	List<UserRelationLinking> findByParentUserIdAndIsActiveTrue(Long userId);

	List<UserRelationLinking> findByParentSocialUIDAndIsActiveTrue(String socialUID);

}
