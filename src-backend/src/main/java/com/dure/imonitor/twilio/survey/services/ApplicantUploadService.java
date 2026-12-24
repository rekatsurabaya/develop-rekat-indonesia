package com.dure.imonitor.twilio.survey.services;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dure.imonitor.twilio.survey.models.ApplicantHolder;
import com.dure.imonitor.twilio.survey.util.ApplicantExcelHelper;
import com.dure.imonitor.user.repos.UserRepository;

@Service
public class ApplicantUploadService {

	@Autowired
	UserRepository repository;

	public ApplicantHolder save(MultipartFile file) {
		try {
			ApplicantHolder holder = ApplicantExcelHelper.excelToApplicants(file.getInputStream());
			return holder;
//			List<User> users = repository.findByProfilePhoneNumberIn(holder.getPhoneNumbers());
//
//			List<User> listOneMatchList = users.stream()
//					.filter(two -> holder.getUsers().stream().anyMatch(
//							one -> two.getProfile().getPhoneNumber().equals(one.getProfile().getPhoneNumber())))
//					.collect(Collectors.toList());
//			List<User> listNotMatchList = holder.getUsers().stream()
//					.filter(two -> users.stream().noneMatch(
//							one -> (two.getProfile().getPhoneNumber().equals(one.getProfile().getPhoneNumber()))))
//					.collect(Collectors.toList());
//
//			listOneMatchList.addAll(listNotMatchList);

			// return repository.saveAll(listOneMatchList);
		} catch (IOException e) {
			throw new RuntimeException("fail to store excel data: " + e.getMessage());
		}
	}

}