package com.dure.imonitor.core.security.jwt;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

//@Singleton
@Component("singleSignOnUtility")
public final class SingleSignOnUtility {

	private static Set<String> singleSignOnSet = new HashSet<String>();

	public static Set<String> getSingleSignOnSet() {
		return singleSignOnSet;
	}
}
