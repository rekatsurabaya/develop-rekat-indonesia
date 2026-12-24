package com.dure.imonitor.core.security.jwt;

import java.security.Key;
import java.util.Date;

import javax.crypto.spec.SecretKeySpec;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.xml.bind.DatatypeConverter;
import net.sf.json.JSONObject;

public class JWTToken {

	private String key = "[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf";

	public  String generateJWT(String inputStr, long ttlMillis) {

	    SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

	    long nowMillis = System.currentTimeMillis();
	    Date now = new Date(nowMillis);

	    byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(key);
	    Key signingKey = new SecretKeySpec(key.getBytes(), signatureAlgorithm.getJcaName());

	    JSONObject loginDetails = JSONObject.fromObject(inputStr);
	    String email = null;
	    if(loginDetails.containsKey("email"))
	    	email = loginDetails.getString("email");
	    else if (loginDetails.containsKey("username"))
	    	email = loginDetails.getString("username");
	    	
	    
	    JwtBuilder builder = Jwts.builder();
		try{
			builder.setIssuedAt(now).setSubject(email).setIssuer("Admin").signWith(signatureAlgorithm, signingKey);
		}catch (Exception e) {
			e.printStackTrace();
		}

	    if (ttlMillis >= 0) {
	    long expMillis = nowMillis + ttlMillis;
	        Date exp = new Date(expMillis);
	        builder.setExpiration(exp);
	    }

	    return builder.compact();
	}
	
	public String parseJWT(String jwt) {

		String body = null;
		
	    Claims claims = Jwts.parser()         
	       .setSigningKey(DatatypeConverter.parseBase64Binary(key))
	       .setSigningKey(key.getBytes())
	       .parseClaimsJws(jwt).getBody();
	    
	    return body;
	}
	
	public String extendExpiration(String jwt){
		parseJWT(jwt);
		
	    SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;

	    long nowMillis = System.currentTimeMillis();
	    Date now = new Date(nowMillis);

	    byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(key);
	    Key signingKey = new SecretKeySpec(key.getBytes(), signatureAlgorithm.getJcaName());
	    
	    Claims claims = Jwts.parser()         
	 	       .setSigningKey(DatatypeConverter.parseBase64Binary(key))
	 	       .setSigningKey(key.getBytes())
	 	       .parseClaimsJws(jwt).getBody();

	    JwtBuilder builder = Jwts.builder();
		try {
			builder.setIssuedAt(now).setSubject(claims.getSubject()).setIssuer(claims.getIssuer()).signWith(signatureAlgorithm, signingKey);
			
		} catch (Exception e) {
			e.printStackTrace();
		}

		
		 Integer timeLimit=null;
		 /* if(ResourceBundle.getBundle("DureAPIData").containsKey("SessionTimeLimit"))
			 timeLimit=Integer.parseInt(ResourceBundle.getBundle("DureAPIData").getString("SessionTimeLimit"));
		 else */
			 //timeLimit = 43200000;
		 
		 //timeLimit = 1200000 ;
		 timeLimit = 7200000;	 
			 
		 
	    long expMillis = nowMillis + timeLimit;
	        Date exp = new Date(expMillis);
	        builder.setExpiration(exp);
	        
	    return builder.compact();
	}
	
	public String getLoginDetailTokenKey(String jwt) {

		String body = null;
		
	    Claims claims = Jwts.parser()         
	       .setSigningKey(DatatypeConverter.parseBase64Binary(key))
	       .setSigningKey(key.getBytes())
	       .parseClaimsJws(jwt).getBody();
	    
	    body = claims.getSubject();
	    
	    return body;
	}
	
/*	public static void main(String[] args) {
		
		JWTToken jwtToken = new JWTToken();
		//jwtToken.key = "[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf[B@72bb2acf";
		
		String token = jwtToken.generateJWT("id", "issuer", "{\"email\":\"admin@duretechnologies.com\",\"password\":\"ivizard@2015\"}", 10000000L);
		System.out.println("token : "+token);
		
		jwtToken.parseJWT(token);
		
		long nowMillis = System.currentTimeMillis();
	    System.out.println(1537790044777L+120000);
		
		//String token = jwtToken.generateJWT("{\"email\":\"aniketg@duretechnologies.com\",\"password\":\"12345\"}",2000000);
		String token = jwtToken.extendExpiration("eyJhbGciOiJIUzI1NiJ9.eyJpYXQiOjE1MzgxMjk4MzAsInN1YiI6InN1YiIsImlzcyI6IkFkbWluIiwiZXhwIjoxNTM4MTMxODMwfQ.P46Cktw5skwYUWDN0LXGl3_G3TF_-c_4APnqWOX6tXs");
		System.out.println("Token = "+token);
		//jwtToken.parseJWT("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCIsInNhbHQiOiIzMTBiZTdkMWJhNGIwMTdhYTEwODNiZjE1ZmFmMWIwOSIsIml2IjoiYmE3NTBhMDcxMGMxYWZhNzg5ZDBjODYxYzhkM2UxNWMifQ.eyJlbmNyIjoiSVc5Wk5PWGNXKytnZjlwb0ZrUHFjLzVEVnl6b0xXUFNYSVdhbS9xQmJDT0dnNU5pU1dpYmc5d1BzRTBYZTg4RWZ5WjROR2JIU2tLUFoyWlRpV1dXZ1lITTd5aXhsQmZpMTNCU0pNSjQ0WE9rUk8zTG5nalR2d2xRMUlDWEppNTJ6NlFvNEdzTis0cTNwdStNN2w2b2dBPT0ifQ.R0v_vr6sBK7tVJB8m2_UV_bBToXbra-pvGw1reTJfmg");
	    //jwtToken.parseJWT("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCIsInNhbHQiOiI5ODY0ZDRiZjVhMTU5YTFlMjBhMDk4YzQ4NDUyYTc4ZiIsIml2IjoiM2I0MjkyNTJmZWYzZjg4Y2NlNTU3N2U4OWU3ODQ4MjQifQ.eyJqdGkiOjEzMzcsImV4cCI6MTUzNzc5MDE2NDc3NywiZGF0YSI6InhQY0hjbFhFbXJKYTBySzRZbmF5MFVFcnkrOHVwRE9mVnFtYm0yeVdNekluVUN1MlRpaWtHZTAxMVNYd3FkV3l2Z2ZxWUw5OWRnZStidGlIZWJqUldqSXpUcS93SVNybk8wUlo1QjlBQUg4PSJ9.Eiul2SDmqRHJEheopyaLeFOTvTLJh4mQflyvJp0RBVA");
	}*/
	
	
	
}
