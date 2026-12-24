package com.dure.imonitor.user.repos;

import java.util.List;
import java.util.Set;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserRegistrationInfo;

/**
 * UserRepository to handle all User API's call interactions with database
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface UserRegistrationInfoRepository extends MongoRepository<UserRegistrationInfo, Long> {

	UserRegistrationInfo findByUserIdAndCommunityId(Long userId, String communityId);

	UserRegistrationInfo findByUserId(Long userId);

	List<UserRegistrationInfo> findByCommunityIdAndRegistrationInfoList_LanguageId(String communityId, Long languageId);

	List<UserRegistrationInfo> findByCommunityId(String communityId);

	List<UserRegistrationInfo> findByCommunityIdAndRegistrationInfoList_LanguageIdAndUserIdIn(String communityId,
			Long languageId, Set<Long> userIds);

	List<UserRegistrationInfo> findByCommunityIdAndUserIdIn(String communityId,Set<Long> userIds);

	List<UserRegistrationInfo> findByCommunityIdAndRegistrationInfoList_LanguageIdAndRegistrationInfoList_RegistrationInfo_QuestionId(
			String communityId, Long valueOf, Integer questionId);

	List<UserRegistrationInfo> findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionId(String communityId,
			Integer questionId);

	UserRegistrationInfo findByUserIdAndRegistrationInfoList_LanguageId(Long userId, Long languageId);

	boolean existsByUserId(Long userId);

	boolean existsBySocialUIDAndCommunityId(String socialUID, String communityId);

	UserRegistrationInfo findBySocialUIDAndCommunityIdAndRegistrationInfoList_LanguageId(Long userId, Long languageId);

	UserRegistrationInfo findBySocialUIDAndCommunityId(String socialUID, String communityId);

	boolean existsByUserIdAndCommunityId(Long id, String communityId);

	UserRegistrationInfo findByCommunityIdAndUserIdAndRegistrationInfoList_RegistrationInfo_QuestionId(String communityId,
			Long userId, Long questionId);

	UserRegistrationInfo findByCommunityIdAndUserId(String communityId, Long userId);
	


	UserRegistrationInfo findByUserIdAndUserTypeIn(Long userId, List<String> roleType);

	UserRegistrationInfo findByUserIdAndUserType(Long id, String userType);

	List<UserRegistrationInfo> findByCommunityIdAndUserTypeIn(String communityId, List<String> userType);

	List<UserRegistrationInfo> findByCommunityIdAndUserIdInAndIsActiveIsTrue(String communityId, Set<Long> userIds);

	List<UserRegistrationInfo> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<UserRegistrationInfo> findByUserIdIn(Set<Long> uids);

	List<UserRegistrationInfo> findByUserIdIn(Object uids);
	
	List<UserRegistrationInfo> findByCommunityIdAndRegistrationInfoList_RegistrationInfo_QuestionIdIn(
            String communityId, List<Integer> questionIds);
}
