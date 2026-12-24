package com.dure.imonitor.reminder.controller;

import java.util.NoSuchElementException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.reminder.model.UserReminderData;
import com.dure.imonitor.reminder.request.AddUserReminderRequest;
import com.dure.imonitor.reminder.request.DeleteReminderRequest;
import com.dure.imonitor.reminder.request.EditReminderRequest;
import com.dure.imonitor.reminder.request.GetAllRemindersforUserRequest;
import com.dure.imonitor.reminder.service.ReminderService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;



@RestController
@RequestMapping(value = { "/v1.0/reminder" })
public class ReminderController {
	
	private static final Logger logger = LogManager.getLogger(ReminderController.class);
	
	
	     @Autowired
	    private ReminderService reminderService;

	     
	     
	     
	    @PostMapping("/addReminder")
	    public ResponseDTO<String> addReminder(@RequestBody @Valid AddUserReminderRequest request,
	                                             HttpServletResponse httpServletResponse) {

	        logger.info("UserReminderController - Inside saveReminder method");

	        ResponseDTO<String> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        String responseMessage = reminderService.addReminder(request);
	        responseDTO.setData(responseMessage);
	        responseDTO.setMessage("Reminder saved successfully");
	        httpStatusCode = HttpStatus.OK.value();

	        httpServletResponse.setStatus(httpStatusCode);
	        responseDTO.setStatus(httpStatusCode);

	        return responseDTO;
	    }

	    
	    @PostMapping("/getAllRemindersforUser")
	    public ResponseDTO<UserReminderData> getAllRemindersforUser(
	            @RequestBody @Valid GetAllRemindersforUserRequest getAllRemindersforUserRequest) {
	        ResponseDTO<UserReminderData> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        try {
	            UserReminderData reminderData = reminderService.getAllRemindersforUser(getAllRemindersforUserRequest);

	            httpStatusCode = HttpStatus.OK.value();
	            responseDTO.setData(reminderData);
	            responseDTO.setMessage("Reminders fetched successfully");
	        } catch (NoSuchElementException e) {
	            httpStatusCode = HttpStatus.NOT_FOUND.value();
	            responseDTO.setMessage(e.getMessage());
	        } catch (Exception e) {
	            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	            responseDTO.setMessage("An unexpected error occurred: " + e.getMessage());
	        }

	        responseDTO.setStatus(httpStatusCode);
	        return responseDTO;
	    }
	    
	    
	    @PostMapping("/editReminder")
	    public ResponseDTO<String> editReminder(@RequestBody @Valid EditReminderRequest editReminderRequest) {
	        ResponseDTO<String> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        try {
	            String responseMessage = reminderService.editReminder(editReminderRequest);

	            httpStatusCode = HttpStatus.OK.value();
	            responseDTO.setData(responseMessage);
	            responseDTO.setMessage("Reminder updated successfully");
	        } catch (NoSuchElementException e) {
	            httpStatusCode = HttpStatus.NOT_FOUND.value();
	            responseDTO.setMessage(e.getMessage());
	        } catch (Exception e) {
	            httpStatusCode = HttpStatus.INTERNAL_SERVER_ERROR.value();
	            responseDTO.setMessage("An unexpected error occurred: " + e.getMessage());
	        }

	        responseDTO.setStatus(httpStatusCode);
	        return responseDTO;
	    }
	    
	    
	    @PostMapping("/deleteReminder")
	    public ResponseDTO<String> deleteReminder(@RequestBody @Valid DeleteReminderRequest deleteReminderRequest) {
	        ResponseDTO<String> responseDTO = new ResponseDTO<>();
	        int httpStatusCode;

	        try {
	            String responseMessage = reminderService.deleteReminder(deleteReminderRequest);
	            httpStatusCode = HttpStatus.OK.value();
	            responseDTO.setMessage(responseMessage);
	        } catch (NoSuchElementException e) {
	            httpStatusCode = HttpStatus.NOT_FOUND.value();
	            responseDTO.setMessage(e.getMessage());
	        }

	        responseDTO.setStatus(httpStatusCode);
	        return responseDTO;
	    }
	    
}
