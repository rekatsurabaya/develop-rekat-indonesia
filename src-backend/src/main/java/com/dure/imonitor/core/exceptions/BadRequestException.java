package com.dure.imonitor.core.exceptions;

import com.dure.imonitor.core.constants.ErrorMessages;

public class BadRequestException extends BaseException {

	private static String message = ErrorMessages.BAD_REQUEST;

	public BadRequestException() {
		super(message);
	}

	public BadRequestException(String message) {
		super(message);
	}

}
