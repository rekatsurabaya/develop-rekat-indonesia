package com.dure.imonitor.reminder.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.reminder.model.UserReminderData;
import com.dure.imonitor.reminder.pojo.ReminderData;
import com.dure.imonitor.reminder.repos.UserReminderDataRepository;
import com.dure.imonitor.reminder.request.AddUserReminderRequest;
import com.dure.imonitor.reminder.request.DeleteReminderRequest;
import com.dure.imonitor.reminder.request.EditReminderRequest;
import com.dure.imonitor.reminder.request.GetAllRemindersforUserRequest;
import com.dure.imonitor.reminder.service.ReminderService;

@Service
public class ReminderServiceImpl implements ReminderService {
	
	private static final Logger logger = LogManager.getLogger(ReminderServiceImpl.class);
	
	    @Autowired
	    MongoTemplate mongoTemplate;
	
	    @Autowired
	    private UserReminderDataRepository userReminderDataRepository;

	    @Override
	    public String addReminder(AddUserReminderRequest request) {
	        Optional<UserReminderData> existingUserReminder = userReminderDataRepository.findByUserId(request.getUserId());

	        UserReminderData userReminderData;
	        if (existingUserReminder.isPresent()) {
	            userReminderData = existingUserReminder.get();
	        } else {
	            userReminderData = new UserReminderData();
	            userReminderData.setId(SequenceGenerator.generateSequence(UserReminderData.SEQUENCE_NAME));
	            userReminderData.setUserId(request.getUserId());
	            userReminderData.setCommunityId(request.getCommunityId());
	            userReminderData.setReminderData(new ArrayList<>());
	        }

	        ReminderData reminderData = new ReminderData();
	        reminderData.setReminderId(SequenceGenerator.generateSequence(ReminderData.SEQUENCE_NAME));
	        reminderData.setTitle(request.getTitle());
	        reminderData.setDescription(request.getDescription());
	        reminderData.setFrequency(request.getFrequency());
	        reminderData.setFromDate(request.getFromDate());
	        reminderData.setToDate(request.getToDate());
	        reminderData.setTime(request.getTime());
	        reminderData.setCreatedDate(LocalDateTime.now());

	        userReminderData.getReminderData().add(reminderData);

	        userReminderDataRepository.save(userReminderData);

	        return "Reminder successfully saved";
	    }

	    @Override
	    public UserReminderData getAllRemindersforUser(GetAllRemindersforUserRequest getAllRemindersforUserRequest) {
	        Query reminderQuery = new Query(Criteria.where("communityId").is(getAllRemindersforUserRequest.getCommunityId())
	                .and("userId").is(getAllRemindersforUserRequest.getUserId())); 

	        UserReminderData reminderData = mongoTemplate.findOne(reminderQuery, UserReminderData.class);

	        if (reminderData == null) {
	            throw new NoSuchElementException("No reminders found for the specified user and community.");
	        }

	        return reminderData; 
	    }

	    
	    @Override
	    public String editReminder(EditReminderRequest request) {
	        Query query = new Query(Criteria.where("communityId").is(request.getCommunityId())
	                .and("userId").is(request.getUserId())
	                .and("reminderData.reminderId").is(request.getReminderId()));

	        UserReminderData userReminderData = mongoTemplate.findOne(query, UserReminderData.class);

	        if (userReminderData == null) {
	            throw new NoSuchElementException("Reminder not found for the specified user and community.");
	        }

	        // Update the reminder
	        for (ReminderData reminder : userReminderData.getReminderData()) {
	            if (reminder.getReminderId().equals(request.getReminderId())) {
	                reminder.setTitle(request.getTitle());
	                reminder.setDescription(request.getDescription());
	                reminder.setFrequency(request.getFrequency());
	                reminder.setFromDate(request.getFromDate());
	                reminder.setToDate(request.getToDate());
	                reminder.setTime(request.getTime());
	                reminder.setCreatedDate(LocalDateTime.now());
	                break;
	            }
	        }

	        mongoTemplate.save(userReminderData);

	        return "Reminder updated successfully";
	    }

	    
	    
	    @Override
	    public String deleteReminder(DeleteReminderRequest deleteReminderRequest) {
	        Query reminderQuery = new Query(Criteria.where("communityId").is(deleteReminderRequest.getCommunityId())
	                .and("userId").is(deleteReminderRequest.getUserId()));

	        UserReminderData userReminderData = mongoTemplate.findOne(reminderQuery, UserReminderData.class);

	        if (userReminderData == null) {
	            throw new NoSuchElementException("No reminders found for the specified user and community.");
	        }

	        boolean removed = userReminderData.getReminderData().removeIf(
	            reminder -> reminder.getReminderId().equals(deleteReminderRequest.getReminderId()));

	        if (!removed) {
	            throw new NoSuchElementException("Reminder with the given ID not found.");
	        }

	        userReminderDataRepository.save(userReminderData);

	        return "Reminder successfully deleted";
	    }
	    

}
