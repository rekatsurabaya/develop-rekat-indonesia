package com.dure.imonitor.core.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.dure.imonitor.core.dto.ResponseDTO;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

//	@Override
//	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
//
//	    HttpHeaders headers, HttpStatus status, WebRequest request) {
//		
//		ResponseDTO<Object> responseDTO = new ResponseDTO<Object>();
//		responseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
//
//		if (Objects.nonNull(ex.getBindingResult().getGlobalError()))
//			responseDTO.setMessage(ex.getBindingResult().getGlobalError().getDefaultMessage());
//		else
//			responseDTO.setMessage(ex.getBindingResult().getFieldError().getDefaultMessage());
//		return new ResponseEntity<Object>(responseDTO, HttpStatus.BAD_REQUEST);
//	}
	
	@ExceptionHandler(Exception.class)
	protected ResponseEntity<Object> handleInternalServerException(HttpServletRequest request, Exception ex) {
		
		ResponseDTO<Object> responseDTO = new ResponseDTO<Object>();
		responseDTO.setMessage(ex.getMessage());
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		
		if (ex instanceof UnauthorizedException)
			status = HttpStatus.UNAUTHORIZED;

		else if (ex instanceof NotFoundException)
			status = HttpStatus.NOT_FOUND;

		else if(ex instanceof BadRequestException)
			status = HttpStatus.BAD_REQUEST;
		
		responseDTO.setStatus(status.value());

		return new ResponseEntity<>(responseDTO, status);
	}
}
