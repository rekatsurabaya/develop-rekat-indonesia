package com.dure.imonitor.reminder.service;
import com.dure.imonitor.reminder.model.UserReminderData;
import com.dure.imonitor.reminder.request.AddUserReminderRequest;
import com.dure.imonitor.reminder.request.DeleteReminderRequest;
import com.dure.imonitor.reminder.request.EditReminderRequest;
import com.dure.imonitor.reminder.request.GetAllRemindersforUserRequest;

public interface ReminderService {
	

	String addReminder(AddUserReminderRequest request);


	UserReminderData getAllRemindersforUser(GetAllRemindersforUserRequest getAllRemindersforUserRequest);


	String editReminder( EditReminderRequest editReminderRequest);


	String deleteReminder( DeleteReminderRequest deleteReminderRequest);

}
