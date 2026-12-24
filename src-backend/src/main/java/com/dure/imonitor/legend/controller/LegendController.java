package com.dure.imonitor.legend.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.legend.model.LegendModel;
import com.dure.imonitor.legend.repo.Legendrepo;
import com.dure.imonitor.legend.request.LegendContentRequest;
import com.dure.imonitor.legend.request.SaveLegendRequest;
import com.dure.imonitor.legend.request.UpdateLegendRequest;
import com.dure.imonitor.legend.serviceimpl.LegendserviceImpl;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletResponse;
@RestController
public class LegendController {
	
	
	@Autowired
	private Legendrepo lr;
	@Autowired
	private LegendserviceImpl lsi;
	
	
	
	
	@PostMapping("/getlegendsById")
	public ResponseDTO<List<LegendModel>> getLegends(@RequestBody LegendContentRequest legendContentRequest,HttpServletResponse httpServletResponse)
	{
	
		UserDTO userDTO = new UserDTO();

		ResponseDTO<List<LegendModel>> responseDTO = new ResponseDTO<List<LegendModel>>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			
			responseDTO.setData(lsi.getAllLegends(legendContentRequest.getId()));
			responseDTO.setMessage("Legends Data Succesfully Fetched");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;

	}

	
	@PostMapping("/updatelegendsById")
	public ResponseDTO<UpdateLegendRequest> updateORsaveLegends(@RequestBody UpdateLegendRequest updateLegendRequest,HttpServletResponse httpServletResponse)
	{
		
	UserDTO userDTO = new UserDTO();

		ResponseDTO<UpdateLegendRequest> responseDTO = new ResponseDTO<UpdateLegendRequest>();

		int httpStatusCode;
		if (Objects.nonNull(userDTO)) {

			
			responseDTO.setData(lsi.updateData(updateLegendRequest));
			responseDTO.setMessage("Legends Data updated");
			httpStatusCode = HttpStatus.OK.value();
		} else {
			httpStatusCode = HttpStatus.UNAUTHORIZED.value();
			responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
		}

		httpServletResponse.setStatus(httpStatusCode);
		responseDTO.setStatus(httpStatusCode);

		return responseDTO;
		}
	@PostMapping("/saveNewLegend")
	public ResponseDTO<String> saveLegends(@RequestBody SaveLegendRequest saveLegendRequest,HttpServletResponse httpServletResponse)
	{
		UserDTO userDTO = new UserDTO();
	ResponseDTO<String> responseDTO = new ResponseDTO<String>();
	int httpStatusCode;
	if (Objects.nonNull(userDTO)) {

		
		responseDTO.setData(lsi.saveData(saveLegendRequest));
		responseDTO.setMessage("Legends Data saved");
		httpStatusCode = HttpStatus.OK.value();
	} else {
		httpStatusCode = HttpStatus.UNAUTHORIZED.value();
		responseDTO.setMessage(ErrorMessages.UNAUTHORIZED);
	}

	httpServletResponse.setStatus(httpStatusCode);
	responseDTO.setStatus(httpStatusCode);

	return responseDTO;
	
		
		
			 
	}



}
