package com.dure.imonitor.reminder.repos;


import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.reminder.model.UserReminderData;
import com.dure.imonitor.reminder.request.GetAllRemindersforUserRequest;

public interface UserReminderDataRepository extends MongoRepository<UserReminderData, Long> {

	Optional<UserReminderData> findByUserId(Long userId);


	Optional<UserReminderData> findByUserIdAndCommunityId(GetAllRemindersforUserRequest getAllRemindersforUserRequest);
	
}
