package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.user.pojo.UserRegQuestionOptionData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegistrationQuestionOptionData {
	private List<UserRegQuestionOptionData> userRegQuestionOptionData;
}
