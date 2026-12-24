package com.dure.imonitor.core.exceptions;

import com.dure.imonitor.core.constants.ErrorMessages;

public class InternalServerException extends BaseException {

	private static String message = ErrorMessages.INTERNAL_SERVER;

	public InternalServerException() {
		super(message);
	}
	public InternalServerException(String myMessage) {
		super(myMessage);
	}

}
