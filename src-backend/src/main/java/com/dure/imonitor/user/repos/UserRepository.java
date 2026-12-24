package com.dure.imonitor.user.repos;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.User;
import com.dure.imonitor.user.model.UserNameProjection;
import com.dure.imonitor.user.model.UserRoleProjection;

/**
 * UserRepository to handle all User API's call interactions with database
 * @author iMonitor Development Team
 * @version 1.0
 */
@Repository
public interface UserRepository extends MongoRepository<User, Long> {

    List<User> findByCommunityId(String communityId);

	boolean existsByUserName(String userName);

	User findByUserName(String userName);

	boolean existsByCommunityIdAndDeviceDetails_SerialNumber(String communityId, String serialNumber);

	User findByCommunityIdAndDeviceDetails_SerialNumber(String communityId, String serialNumber);

	List<User> findByCommunityIdAndRoleTypeIn(String communityId, List<String> roleType);

	List<User> findByCommunityIdAndRoleTypeInAndIdNot(String communityId, List<String> roleType, Long userId);

	User findByIdAndCommunityId(Long userId, String communityId);

	boolean existsByIdAndCommunityId(Long userId, String communityId);
	
	List<User> findByCommunityIdAndRoleTypeInAndIsActive(String communityId, List<String> roleType,Boolean isactive);
	
	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndIsActive(String communityId, List<String> roleType,String Province,Boolean isactive);
	
	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActive(String communityId, List<String> roleType,String Province,String District,Boolean isactive);
	
	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveAndCreatedDateGreaterThanEqual(String communityId, List<String> roleType,String Province,String District,Boolean isactive,Date from);
	
	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveAndCreatedDateBetween(String communityId, List<String> roleType,String Province,String District,Boolean isactive,Date from,Date to);
	
	List<User> findByCommunityIdAndRoleTypeInAndIsActiveAndCreatedDateBetween(String communityId, List<String> roleType,Boolean isactive,Date from,Date to);
	
	List<User> findByCommunityIdAndRoleTypeInAndIsActiveAndCreatedDateGreaterThanEqual(String communityId, List<String> roleType,Boolean isactive,Date from);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveOrderByLocationDetails_ProvinceAsc(String communityId, List<String> roleType,Boolean isactive);

	List<User> findByCommunityIdAndIdIn(String communityId, List<Long> userList);
	
	List<User> findByCommunityIdAndRoleType(String communityId, String roleType);
	
	List<User> findByCommunityIdOrderById(String communityId);

	boolean existsByUserNameAndCommunityId(String email, String communityId);

	User findByUserNameAndCommunityId(String email, String communityId);
	
	List<User> findByCommunityIdAndRoleTypeInAndIsActiveOrderByLocationDetails_CountryAsc(String communityId, List<String> roleType,Boolean isactive);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveAndLocationDetails_Country(String communityId,
			List<String> roleType, Boolean isactive, String country);
	
	List<User> findByCommunityIdAndRoleTypeInAndCreatedDateBetween(String communityId, List<String> roleType,Date from,Date to);

	Boolean existsByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(String communityId, String serialNumber,
			Boolean isActive);

	User findByCommunityIdAndDeviceDetails_SerialNumberAndIsActive(String communityId, String serialNumber, Boolean isActive);

	Boolean existsByUserNameAndIsActive(String userName,Boolean isActive);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderIn(String communityId, List<String> roleType,
			List<String> gender);

	boolean existsByCommunityIdAndCommunicationDetails_SnatchbotUserId(String communityId, String snatchbotUserId);
  
	List<User> findByCommunityIdAndRoleTypeOrderById(String communityId, String roleType);

	List<User> findByCommunityIdAndIsActiveOrderByLocationDetails_ProvinceAsc(String communityId, Boolean true1);
	
	User findByCommunityIdAndCommunicationDetails_SnatchbotUserId(String communityId, String snatchbotUserId);

	boolean existsByIdAndCommunityIdAndForumDetails_ForumId(Long userId, String communityId, Long forumId);

	List<User> findByCommunityIdAndRoleTypeInAndForumDetails_ForumChatApproval(String communityId,
			List<String> roleType, Boolean forumChatApproval);

	List<User> findByCommunityIdAndRoleTypeInAndIdNotAndForumDetails_ForumId(String communityId,
			List<String> roleType, Long userId, Long forumId);

	boolean existsByCommunityIdAndCommunicationDetails_Channel(String communityId, String channelName);

	Long countByCommunityIdAndCommunicationDetails_Channel(String communityId, String channelName);

	List<User> findByCommunityIdAndRoleTypeInOrderByLastModifiedDateDesc(String communityId, List<String> roleType);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderInOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType, List<String> gender);

	List<User> findByCommunityIdAndRoleTypeInAndIdNotOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType, Long userId);

	List<User> findByCommunityIdOrderByLastModifiedDateDesc(String communityId);

	List<User> findByCommunityIdAndRoleTypeInAndIdOrderByLastModifiedDateDesc(String communityId, List<String> roleType,
			Long userId);

	List<User> findByProfilePhoneNumber(String phoneNumber);
	List<User> findByProfilePhoneNumberIn(List<String> phoneNumbers);

	boolean existsByCommunityIdAndSocialUIDAndDeviceDetails_SerialNumberAndIsActive(String communityId,
			String socialUID, String serialNumber, Boolean true1);

	boolean existsByCommunityIdAndExternalUser_QrCode(String communityId, String qrCode);

	boolean existsByCommunityIdAndExternalUser_QrCodeAndExternalUserFlag(String communityId, String qrCode,
			Boolean isactive);

	User findByCommunityIdAndDeviceDetails_SerialNumberAndExternalUser_QrCodeAndExternalUserFlagAndIsActive(
			String communityId, String serialNumber, String qrCode, Boolean externalUserFlag, Boolean isactive);

	List<User> findByCommunityIdAndForumDetails_ForumId(String communityId, Long forumId);

	List<User> findByCommunityIdAndIsActiveTrue(String communityId);

	List<User> findByCommunityIdAndIsActiveTrueAndForumDetails_ForumId(String communityId, Long groupId);

	//User findBySocialUID(String socialUID);
	
	Long countByCommunityIdAndCommunicationDetailLst_Channel(String communityId, String channelName);

	User findByIdAndCommunityIdAndIsActiveTrue(Long groupCreatedBy, String communityId);

	boolean existsByIdAndCommunityIdAndIsActiveTrue(Long groupCreatedBy, String communityId);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveTrue(String communityId, List<String> roleType);

	List<User> findByCommunityIdAndProfilePhoneNumber(String communityId,String phoneNumber);

	boolean existsByCommunityIdAndSocialUIDAndIsActive(String communityId, String socialUID, Boolean true1);

	boolean existsByCommunityIdAndProfile_PhoneNumber(String communityId, String phoneNumber);

	User findByCommunityIdAndProfile_PhoneNumber(String communityId, String phoneNumber);

	boolean existsByCommunityIdAndSocialUID(String communityId, String socialUID);

	boolean existsByCommunityIdAndSocialUIDAndIsActiveTrue(String communityId, String socialUID);

	User findByCommunityIdAndSocialUIDAndIsActiveTrue(String communityId, String socialUID);

	List<User> findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetween(String communityId, Date startDate,
			Date endDate);
	
	//for LocationFilter with Date
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryInAndLastModifiedDateBetween(String communityId,List<String> country , Date startDate,
			Date endDate);
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceInAndLastModifiedDateBetween(String communityId, List<String> province ,Date startDate,
			Date endDate);
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictInAndLastModifiedDateBetween(String communityId, List<String> district ,Date startDate,
			Date endDate);
	
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryIn(String communityId, List<String> country);
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceIn(String communityId, List<String> province );
	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictIn(String communityId, List<String> district );
	//

	List<User> findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetweenOrderByLastModifiedDateAsc(String communityId,
			Date startDate, Date endDate);

	List<User> findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateAsc(String communityId);

	List<User> findByCommunityIdAndRoleTypeAndIsActiveTrue(String communityId, String roleType);

	boolean existsByUserNameAndCommunityIdAndIsActive(String string, String communityId, Boolean true1);


	boolean existsByCommunityIdAndIdAndIsActive(String communityId, Long healthWorkerId, Boolean true1);

	boolean existsByIdAndIsActiveTrue(Long userId);

	User findByIdAndIsActiveTrue(Long userId);
	
	List<User> findByHealthWorkerIdAndCommunityIdAndIsActiveTrue(Long healthWorkerId, String CommunityId);

	boolean existsByCommunityId(String communityId);

	User findByCommunityIdAndSocialUID(String communityId, String socialUUID);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveTrueOrderByLastModifiedDateDesc(
			String communityId, List<String> roleType, List<String> gender,Pageable pageable);

	List<User> findByCommunityIdAndRoleTypeInAndIdAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType, Long searchUserId,Pageable pageable);

	List<User> findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId,Pageable pageable);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType,Pageable pageable);

	List<User> findByIdIn(List<Long> userOrderList);

	List<User> findByCommunityIdAndIsActiveIsTrue(String communityId);

	List<User> findByCommunityIdAndCommunicationDetailLst_ChannelAndIsActiveIsTrue(String communityId,
			String channelName);

	List<User> findByCommunityIdAndCommunicationDetailLst_ChannelAndAndIsActiveIsTrueAndLastModifiedDateBetween(
			String communityId, String channelName, Date startDate, Date endDate);

	List<User> findByCommunityIdAndCommunicationDetailLst_ChannelAndIsActiveIsTrueAndLastModifiedDateBetween(
			String communityId, String channelName, Date startDate, Date endDate);


	List<User> findByCommunityIdAndHealthWorkerIdAndIsActiveTrueOrderByIdDesc(String communityId, Long healthWorkerId);

	List<User> findByCommunityIdAndIsActiveTrueAndCreatedDateBetween(String communityId, Date from, Date to);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveOrderByIdDesc(String communityId, List<String> roleType,
			Boolean isactive);

	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndIsActiveOrderByIdDesc(String communityId,
			List<String> roleType, String province, Boolean isactive);

	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveOrderByIdDesc(
			String communityId, List<String> roleType, String province, String district, Boolean isactive);

	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveAndCreatedDateGreaterThanEqualOrderByIdDesc(
			String communityId, List<String> roleType, String province, String district, Boolean isactive, Date from);

	List<User> findByCommunityIdAndRoleTypeInAndLocationDetails_ProvinceInAndLocationDetails_DistrictInAndIsActiveAndCreatedDateBetweenOrderByIdDesc(
			String communityId, List<String> roleType, String province, String district, Boolean isactive, Date from,
			Date to);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveAndCreatedDateGreaterThanEqualOrderByIdDesc(String communityId,
			List<String> roleType, Boolean isactive, Date from);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveAndCreatedDateBetweenOrderByIdDesc(String communityId,
			List<String> roleType, Boolean isactive, Date from, Date to);

	boolean existsByCommunityIdAndExternalUser_UserUUID(String communityId, String userUUID);

	boolean existsByCommunityIdAndExternalUser_UserUUIDAndExternalUserFlag(String communityId, String userUUID,
			Boolean true1);

	User findByCommunityIdAndDeviceDetails_SerialNumberAndExternalUser_UserUUIDAndExternalUserFlagAndIsActive(
			String communityId, String serialNumber, String userUUID, Boolean externalUserFlag, Boolean true1);

	User findByCommunityIdAndExternalUser_UserUUIDAndIsActive(String communityId, String userUUID, Boolean true1);

	boolean existsByCommunityIdAndExternalUser_UserUUIDAndIsActive(String communityId, String userUUID, Boolean true1);

	User findByCommunityIdAndExternalUser_UserUUIDAndExternalUserFlagAndIsActive(String communityId, String userUUID,
			Boolean externalUserFlag, Boolean true1);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveTrueOrderByLastModifiedDateDesc(
			String communityId, List<String> roleType, List<String> gender);

	List<User> findByCommunityIdAndRoleTypeInAndIdAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType, Long searchUserId);

	List<User> findByCommunityIdAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveTrueOrderByLastModifiedDateDesc(String communityId,
			List<String> roleType);

	User findBySocialUIDAndId(String from, Long userId);

	List<User> findByCommunityIdAndHealthWorkerIdAndRoleIdAndIsActiveTrueOrderByIdDesc(String communityId,
			Long healthworkerId, Long roleId);

	User findByCommunityIdAndSocialUIDAndIsActiveIsTrue(String communityId, String socialUUID);

	List<User> findByCommunityIdAndRoleIdAndIsActiveTrue(String communityId, Long roleId);

	List<User> findByCommunityIdAndCommunicationDetails_ChannelInAndIsActiveIsTrueOrderByIdDesc(String communityId,
			List<String> channelNames);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderInAndIsActiveIsTrueOrderByIdDesc(String communityId,
			List<String> roleType, List<String> gender);

	List<User> findByCommunityIdAndIsActiveIsTrueOrderByIdDesc(String communityId);

	List<User> findByCommunityIdAndRoleTypeInAndIsActiveIsTrueOrderByIdDesc(String communityId, List<String> roleType);

	List<User> findByCommunityIdAndRoleTypeInAndProfile_GenderInOrderByIdDesc(String communityId, List<String> roleType,
			List<String> gender);

	List<User> findByCommunityIdOrderByIdDesc(String communityId);

	List<User> findByCommunityIdAndRoleTypeInOrderByIdDesc(String communityId, List<String> roleType);

	List<User> findByCommunityIdAndIsActiveIsTrueAndCreatedDateBetweenOrderByIdDesc(String communityId, Date from,
			Date to);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictInAndLastModifiedDateBetweenAndRoleTypeIn(
			String communityId, List<String> district, Date from, Date to, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceInAndLastModifiedDateBetweenAndRoleTypeIn(
			String communityId, List<String> province, Date from, Date to, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryInAndRoleTypeIn(String communityId,
			List<String> district, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_ProvinceInAndRoleTypeIn(String communityId,
			List<String> province, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndRoleTypeIn(String communityId, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndLastModifiedDateBetweenAndRoleTypeIn(String communityId, Date from,
			Date to, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_CountryInAndLastModifiedDateBetweenAndRoleTypeIn(
			String communityId, List<String> country, Date from, Date to, List<String> aPPLICANT_ROLE_TYPE);

	List<User> findByCommunityIdAndIsActiveTrueAndRoleTypeInAndCreatedDateBetween(String communityId,
			List<String> aPPLICANT_GUESTUSER_TYPE, Date startDate, Date endDate);


	List<User> findByCommunityIdAndIsActiveIsTrueAndCreatedDateLessThanEqual(String communityId, Date upperlimit);

	List<User> findByCommunityIdAndIsActiveIsTrueAndCreatedDateLessThan(String communityId, Date upperlimit);
	
	
	List<User> findBySocialUIDAndIsActiveIsTrueOrderByIdDesc(String socialUID);

	List<User> findByCommunityIdAndCihrStatusNotNull(String communityId);

	List<User> findByCommunityIdAndIsActiveTrueAndCreatedDateBetweenAndRoleTypeIn(String communityId, Date startDate,
			Date endDate, List<String> aPPLICANT_ROLE_TYPE);
	List<User> findByCommunityIdAndIsActiveIsTrueAndCreatedDateLessThanAndRoleTypeIn(String communityId,
			Date upperlimit, List<String> aPPLICANT_ROLE_TYPE);

	//List<User> findByCommunityIdAndIsActiveTrueAndCreatedDateBetween(String communityId, LocalDate startDate,
		//	LocalDate endDate);

//	Long countByCommunityIdAndIsActiveTrueAndCreatedDateBetween(String communityId, LocalDate startDate,
//			LocalDate endDate);

	Long countByCommunityIdAndIsActiveTrueAndCreatedDate(LocalDate currentDate);

	//Long countByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqual(String communityId, LocalDate plusDays);

	List<User> findByCommunityIdAndIsActiveAndCihrStatusNotNull(String communityId, boolean b);

	Long countByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeEquals(String communityId,
			LocalDate plusDays, String string);

	Long countByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeEquals(String communityId,
			LocalDate startDate, LocalDate endDate, String string);

	List<User> findBycommunityIdAndIsActiveTrue(String communityId);

	List<User> findByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeIn(String communityId,
			Date startDate, List<String> aPPLICANT_ROLE_LIST);

	List<User> findByCommunityIdAndIsActiveTrueAndCreatedDateLessThanEqualAndRoleTypeIn(String communityId,
			LocalDate plusDays, List<String> aPPLICANT_ROLE_LIST);


	User findByCommunityIdAndSocialUIDAndExternalUser_QrCodeAndExternalUserFlagAndIsActive(String communityId,
			String socialUID, String qrCode, Boolean externalUserFlag, Boolean true1);

	User findByCommunityIdAndSocialUIDAndIsActive(String communityId, String socialUID, Boolean true1);

	List<User> findByCommunityIdAndIsActiveTrueAndLocationDetails_DistrictInAndRoleTypeIn(String communityId,
			List<String> district, List<String> aPPLICANT_ROLE_TYPE);
	
	List<User> findByIdIn(Set<Long> userIds);
	
	boolean existsByUserNameAndCommunityIdAndIsActiveTrue(String userName, String communityId);

	List<UserNameProjection> findProjectedByIdIn(Set<Long> userIds);
	
	List<UserRoleProjection> findByIdInAndCommunityIdAndRoleTypeIgnoreCase(List<Long> batch, String communityId, String roleType);
	
	List<UserRoleProjection> findProjectedByCommunityIdAndIsActiveTrue(String communityId);
}
