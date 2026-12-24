package com.dure.imonitor.project.controller;

import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.dure.imonitor.core.dto.ResponseDTO;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.exceptions.UnauthorizedException;

/**
 * Project APIs always return HTTP 200; callers read business outcome from
 * {@code ResponseDTO.status} / {@code message} (encryption-friendly).
 */
@ControllerAdvice(assignableTypes = ProjectController.class)
public class ProjectApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler({ BadRequestException.class, NotFoundException.class, UnauthorizedException.class,
			Exception.class })
	protected ResponseEntity<Object> handleProjectApiException(Exception ex) {
		ResponseDTO<Object> responseDTO = new ResponseDTO<>();
		HttpStatus logicalStatus = HttpStatus.INTERNAL_SERVER_ERROR;
		if (ex instanceof UnauthorizedException) {
			logicalStatus = HttpStatus.UNAUTHORIZED;
		} else if (ex instanceof NotFoundException) {
			logicalStatus = HttpStatus.NOT_FOUND;
		} else if (ex instanceof BadRequestException) {
			logicalStatus = HttpStatus.BAD_REQUEST;
		}
		responseDTO.setStatus(logicalStatus.value());
		responseDTO.setMessage(ex.getMessage());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ResponseDTO<Object> responseDTO = new ResponseDTO<>();
		responseDTO.setStatus(HttpStatus.BAD_REQUEST.value());
		if (Objects.nonNull(ex.getBindingResult().getGlobalError())) {
			responseDTO.setMessage(ex.getBindingResult().getGlobalError().getDefaultMessage());
		} else if (Objects.nonNull(ex.getBindingResult().getFieldError())) {
			responseDTO.setMessage(ex.getBindingResult().getFieldError().getDefaultMessage());
		} else {
			responseDTO.setMessage("Validation failed");
		}
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);
	}
}
