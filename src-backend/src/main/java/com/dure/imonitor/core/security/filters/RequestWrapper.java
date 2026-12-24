package com.dure.imonitor.core.security.filters;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringEscapeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BadRequestException;
import com.dure.imonitor.core.security.jwt.AESDure;
import com.dure.imonitor.core.security.jwt.JWTToken;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import net.sf.json.JSONObject;

public class RequestWrapper extends HttpServletRequestWrapper {

	private final Logger log = LoggerFactory.getLogger(RequestWrapper.class);
	

	@Value("${dure.tokenExpiryTime}")
	private Long tokenExpiryTime;

	private String decryptedcode = "";
	private StringBuffer redirectURL = null;
	private String loginDetailtoken = null;
	private String salt = null;
	private String iv = null;
	private String token = null;
	
	public RequestWrapper(HttpServletRequest request, HttpServletResponse resp){
		super(request);
		try {
			BufferedReader bufferedReader = null;
			InputStream inputStream = request.getInputStream();
			StringBuilder stringBuilder = new StringBuilder();
			JWTToken jwtToken = new JWTToken();

			if (inputStream != null) {
				bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
				char[] charBuffer = new char[128];
				int bytesRead = -1;
				while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
					stringBuilder.append(charBuffer, 0, bytesRead);
				}
			}

			if (!"GET".equalsIgnoreCase(request.getMethod()) && (request.getHeader("_1") != null && request.getHeader("_2") != null)
					&& (JSONObject.fromObject(stringBuilder.toString()).containsKey("_r") || JSONObject.fromObject(stringBuilder.toString()).containsKey("token")
							|| JSONObject.fromObject(stringBuilder.toString()).containsKey("_dlt") 
							|| JSONObject.fromObject(stringBuilder.toString()).containsKey("_drp"))) {

				// login encryption logic
		    	 if(request.getRequestURL().toString().endsWith("dashboardLogin") && JSONObject.fromObject(stringBuilder.toString()).containsKey("_dlt") ){
		    		 
		    		 tokenExpiryTime = 1800000l;
		    		 
		    		 JSONObject tokenObject = JSONObject.fromObject(stringBuilder.toString());
		    		 loginDetailtoken = tokenObject.getString("_dlt");
		    		 salt = request.getHeader("_1");
		    		 iv = request.getHeader("_2");
		    		 decryptedcode = AESDure.decryptString(loginDetailtoken,salt,iv);
		    		 token = jwtToken.generateJWT(decryptedcode,Long.valueOf(tokenExpiryTime));
		    	
		    	 }else if(JSONObject.fromObject(stringBuilder.toString()).containsKey("_r")) {

		        String encryptedData = JSONObject.fromObject(stringBuilder.toString()).getString("_r");
				String salt = request.getHeader("_1");
				String iv = request.getHeader("_2");
				
				decryptedcode = AESDure.decryptString(encryptedData, salt, iv);

		    	 }else if(JSONObject.fromObject(stringBuilder.toString()).containsKey("_drp")  && ((!request.getRequestURL().toString().contains("forgotPassword")) 
						 && (!request.getRequestURL().toString().contains("resetPassword"))
						 && (!request.getRequestURL().toString().contains("registerCommunity"))&&(!request.getRequestURL().toString().contains("downloadExcel")))){
					 token = request.getHeader("auth-token");
					 token = jwtToken.extendExpiration(token);
					 String encryptedData = JSONObject.fromObject(stringBuilder.toString()).getString("_drp");
						String salt = request.getHeader("_1");
						String iv = request.getHeader("_2");
						
						decryptedcode = AESDure.decryptString(encryptedData, salt, iv);
				}else if(JSONObject.fromObject(stringBuilder.toString()).containsKey("_drp")  && ((request.getRequestURL().toString().contains("forgotPassword")) 
						 || (request.getRequestURL().toString().contains("resetPassword"))
						 || (request.getRequestURL().toString().contains("registerCommunity")) || (request.getRequestURL().toString().contains("download")) 
						 || (request.getRequestURL().toString().contains("upload")))) {
					
					String encryptedData = JSONObject.fromObject(stringBuilder.toString()).getString("_drp");
					String salt = request.getHeader("_1");
					String iv = request.getHeader("_2");
					
					decryptedcode = AESDure.decryptString(encryptedData, salt, iv);
				}
				else {
					/*Enumeration<String> str = request.getHeaderNames();
					List<String> list = Collections.list(str);
					for(String string : list) {
						if(request.getHeader(string).contains("swagger-ui.html")) {
							decryptedcode = stringBuilder.toString();
						}
					}*/
					decryptedcode = stringBuilder.toString();
				}
					
				
						
			}		
			else {
				/*Enumeration<String> str = request.getHeaderNames();
				List<String> list = Collections.list(str);
				for(String string : list) {
					if(request.getHeader(string).contains("swagger-ui.html")) {
						decryptedcode = stringBuilder.toString();
					}
				}*/
				decryptedcode = stringBuilder.toString();
			}
		    	
		     // TODO : XSSF attack detection code is disabled. Need to enable
/*
			if(!request.getMethod().equalsIgnoreCase("GET")){
			  boolean validate = validateParameters();
			  if(!validate) 
			     redirectURL = new StringBuffer("/tokenMalformedController");
				}*/
			if(decryptedcode.contains("85f1e7f4a11d62d1dc8179d40efa73e0") || decryptedcode.contains("d03f65f38875954eae2e753037fe4a0e")) {
				//decryptedcode = null;
				throw new BadRequestException(ErrorMessages.COMMUNITY_RESTRICTED);
			}
		 }catch(ExpiredJwtException ee){
	    	 log.error("JWT Token Expired.");
	    	 ee.printStackTrace();
	    	 ee.printStackTrace();
	    	 redirectURL = new StringBuffer("/tokenExpiredController");
		 } catch(MalformedJwtException me){
	    	 log.error("Malformed Input Detected.");
	    	 me.printStackTrace();
	    	 redirectURL = new StringBuffer("/tokenMalformedController");
	     }catch(IllegalArgumentException iae){
	    	 if("JWT String argument cannot be null or empty.".equalsIgnoreCase(iae.getMessage()))
	    	 log.error("JWT Token Not Found.");
	    	 iae.printStackTrace();
	    	 redirectURL = new StringBuffer("/tokenNotFoundController");
	     }
		catch (Exception e) {
			e.printStackTrace();
			redirectURL = new StringBuffer("/GeneralError");
		}
	}

	@Override
	public ServletInputStream getInputStream() throws IOException {
		final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(decryptedcode.getBytes());
		ServletInputStream servletInputStream = new ServletInputStream() {
			@Override
			public int read() throws IOException {
				return byteArrayInputStream.read();
			}

			@Override
			public boolean isFinished() {
				return false;
			}

			@Override
			public boolean isReady() {
				return false;
			}

			@Override
			public void setReadListener(ReadListener listener) {

			}
		};
		return servletInputStream;
	}

	@Override
	public BufferedReader getReader() throws IOException {
		return new BufferedReader(new InputStreamReader(this.getInputStream()));
	}

	public String getBody() {
		return this.decryptedcode;
	}

	public StringBuffer getRedirectURL() {
		return redirectURL;
	}

	public void setRedirectURL(StringBuffer redirectURL) {
		this.redirectURL = redirectURL;
	}

	public boolean validateParameters() {

		boolean validate = true;

		validate = stripXSS(decryptedcode);
		if (!validate) {
			return validate;
		}
		// HTML transformation characters
		org.springframework.web.util.HtmlUtils.htmlEscape(decryptedcode);

		// SQL injection characters
		StringEscapeUtils.escapeSql(decryptedcode);

		validate = cleanSQLInject(decryptedcode);

		if (!validate) {
			return validate;
		}

		return validate;

	}

	public boolean stripXSS(String value) {

		// log.info(" Value : " + value);
		boolean success = true;

		if (value != null) {

			// NOTE: It's highly recommended to use the ESAPI library and uncomment the
			// following line to

			// avoid encoded attacks.

			// value = ESAPI.encoder().canonicalize(value);

			// Avoid null characters

			value = value.replaceAll("", "");

			// Remove all sections that match a pattern

			for (Pattern scriptPattern : patterns) {

				// value = scriptPattern.matcher(value).find().replaceAll("");
				if (scriptPattern.matcher(value).find()) {
					log.info(" Script identified !     ");
					success = false;
					return success;
				}

			}

		}

		return success;

	}

	public boolean cleanSQLInject(String src) {

		String temp = src;
		boolean validate = true;
		if (src != null) {

			if (!src.contains("operation"))
				src = src.replaceAll("insert", "forbidI").replaceAll("delete", "forbidD");
			else
				src = src.replaceAll("insert", "forbidI").replaceAll("delete",
						"forbidD");

			if (src.contains("1=1")) {
				validate = false;
				return validate;
			}

			if (!temp.equals(src)) {
				log.info(" Input information exists SQL attack ");
				validate = false;
				return validate;
			}
		}
		return validate;
	}

	private static Pattern[] patterns = new Pattern[] {

			// Script fragments

			Pattern.compile("><script>(.*?)</script>", Pattern.CASE_INSENSITIVE),

			Pattern.compile(".*<\\\\s*script\\\\s*>.*", Pattern.CASE_INSENSITIVE),

			Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'",
					Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),

			Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"",
					Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),

			// lonely script tags

			Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),

			Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),

			// eval(...)

			Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),

			// expression(...)

			Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL),

			// javascript:...

			Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),

			// vbscript:...

			Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),

			// onload(...)=...

			Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL)

	};

	public String getToken() {
		return token;
	}

}