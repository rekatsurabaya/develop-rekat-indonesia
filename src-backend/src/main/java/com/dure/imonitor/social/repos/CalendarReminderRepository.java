package com.dure.imonitor.social.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.model.CalendarReminders;

public interface CalendarReminderRepository extends MongoRepository<CalendarReminders, Long>{

	List<CalendarReminders> findByUserIdAndIsactiveTrue(Long userId);

	List<CalendarReminders> findByCommunityIdAndUserIdAndIsactiveTrue(String communityId,
			Long userId);

	CalendarReminders findByIdAndIsactive(Long reminderId, Boolean true1);

	List<CalendarReminders> findByCommunityIdAndSocialUIDAndIsactiveTrue(String communityId, String socialUID);

}
