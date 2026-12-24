package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRegQuestionOptionData {
	private List<Long> questionIds;
	private List<String> optionMap;
	private List<UserRegQuestionOptionData> dependentUserRegQuestionOptionData;
}
