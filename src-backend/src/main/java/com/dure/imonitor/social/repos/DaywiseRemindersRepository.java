package com.dure.imonitor.social.repos;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.dure.imonitor.social.model.DaywiseReminders;


public interface DaywiseRemindersRepository extends MongoRepository<DaywiseReminders, Long> {

	List<DaywiseReminders> findByReminderIdAndIsTriggeredAndIsExecutedOrderById(Long reminderId, Boolean isTriggered, Boolean isExecuted);

	List<DaywiseReminders> findByReminderIdIn(List<Long> reminderIds);

	List<DaywiseReminders> findByReminderId(Long reminderId);

	List<DaywiseReminders> findByReminderIdInAndIsactive(List<Long> reminderIds, Boolean true1);

}
