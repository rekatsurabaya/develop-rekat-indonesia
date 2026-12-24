package com.dure.imonitor.user.repos;

import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.dure.imonitor.user.model.UserActivityData;
import com.dure.imonitor.user.request.UserCheckoutRequest;

@Repository
public interface UserActivityDataRepository extends MongoRepository<UserActivityData,Long>{


	List<UserActivityData> findByCommunityIdOrderByUserId(String communityId);

	List<UserActivityData> findByCommunityIdAndCreatedDateBetweenOrderByUserId(String communityId, Date fromDate,
			Date toDate);

//	List<UserActivityData> findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(
//			String communityId, Long userId, Date startOfDay, Date now);

	//List<UserActivityData> findByCommunityIdAndUserIdOrderByUserCheckedInDesc(String communityId, Long userId);

//	List<UserActivityData> findByCommunityIdAndUserIdOrderByUserCheckedOutDesc(String communityId, Long userId, Date startOfDay,
//			Date now);

//	List<UserActivityData> findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(String communityId,
//			Long userId, Date startOfDay, Date now);

	//List<UserActivityData> findByUserCheckedInBetweenAndUserCheckedOutIsNull(Date endOfDay);



	List<UserActivityData> findByUserCheckedInBetweenAndUserCheckedOutIsNull(Date endOfDay, Date now);

//	List<UserActivityData> findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(
//			UserCheckInRequest userCheckInRequest, Date startOfDay, Date now);

	List<UserActivityData> findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(UserCheckoutRequest userCheckoutRequest,
			Date startOfDayout, Date now);

	List<UserActivityData> findByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserId(String communityId,
			Long userId, Date startOfDay, Date now);


	boolean existsByCommunityIdAndUserIdAndUserCheckedInBetween(
            String communityId,
            Long userId,
            Date startOfDay,
            Date endOfDay
    );
	
	UserActivityData findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInAsc(
	        String communityId,
	        Long userId,
	        Date startOfDay,
	        Date endOfDay
	);
	
	UserActivityData findFirstByCommunityIdAndUserIdAndUserCheckedInBetweenOrderByUserCheckedInDesc(
	        String communityId,
	        Long userId,
	        Date startOfDay,
	        Date endOfDay
	);
//	List<UserActivityData> findByCommunityIdAndCreatedDateBetweenOrderByUserIdWithLimit(String communityId,
//			Date fromDate, Date toDate, Integer limitFrom, Integer limitTo);
//
//	List<UserActivityData> findByCommunityIdOrderByUserIdWithLimit(String communityId, Integer limitFrom,
//			Integer limitTo);

//	UserActivityData findByCommunityIdAndUserIdAndUserCheckedOutBetweenOrderByUserId(String communityId, Long userId,
//			Date startOfDay, Date now);



	

	

}
