package com.dure.imonitor.core.exceptions;

import com.dure.imonitor.core.constants.ErrorMessages;

public class UnauthorizedException extends BaseException {

	private static String message = ErrorMessages.UNAUTHORIZED;

	public UnauthorizedException() {
		super(message);
	}

	public UnauthorizedException(String message) {
		super(message);
	}

}
