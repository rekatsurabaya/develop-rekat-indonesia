package com.dure.imonitor.word.controller;

import java.util.List;
import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.word.model.AbusiveWordModel;
import com.dure.imonitor.word.repository.AbusiveWordRepository;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1.0/word")
public class AbusiveWordController {
	private static final Logger logger = LogManager.getLogger(AbusiveWordController.class);

	@Autowired
	AbusiveWordRepository wordRepository;

	@PostMapping("/addWords")
	public ResponseDTO<AbusiveWordModel> addWord(@RequestBody @Valid AbusiveWordModel AbusiveWordModel,
			HttpServletResponse httpServletResponse) {

		logger.info("WordController - Inside addWords method");

		ResponseDTO<AbusiveWordModel> responseDTO = new ResponseDTO<AbusiveWordModel>();
		int httpStatusCode;

		// TODO: Need to uncomment once Token is Generated
		UserDTO userDTO = new UserDTO(); // tokenManager.getUser(accessToken);

		if (Objects.nonNull(userDTO)) {
			List<AbusiveWordModel> existingAbusiveWordModels = wordRepository.findByLanguageId(AbusiveWordModel.getLanguageId());

			if (!existingAbusiveWordModels.isEmpty()) {
				AbusiveWordModel existingAbusiveWordModel = existingAbusiveWordModels.get(0);
				existingAbusiveWordModel.setWords(AbusiveWordModel.getWords());
				AbusiveWordModel = existingAbusiveWordModel;
				responseDTO.setMessage("Words updated successfully");
			} else {
				// If not, create a new entry
				AbusiveWordModel.setId(SequenceGenerator.generateSequence(AbusiveWordModel.SEQUENCE_NAME));
				responseDTO.setMessage("Words added successfully");
			}

			responseDTO.setData(wordRepository.save(AbusiveWordModel));
			httpStatusCode = HttpStatus.OK.value();

		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

	@PostMapping("/getWordListByLanguageId")
	public ResponseDTO<List<AbusiveWordModel>> getWordListByLanguageId(@RequestBody AbusiveWordModel AbusiveWordModel,
			HttpServletResponse httpServletResponse) {

		logger.info("WordController - Inside getWordListByLanguageId method");

		ResponseDTO<List<AbusiveWordModel>> responseDTO = new ResponseDTO<>();
		int httpStatusCode;

		List<AbusiveWordModel> wordList = wordRepository.findByLanguageId(AbusiveWordModel.getLanguageId());

		if (wordList.isEmpty()) {
			httpStatusCode = HttpStatus.NOT_FOUND.value();
			responseDTO.setMessage("No words found for the given languageId");
		} else {
			responseDTO.setData(wordList);
			responseDTO.setMessage("Words retrieved successfully");
			httpStatusCode = HttpStatus.OK.value();
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
	}

}
