package com.dure.imonitor.core.security.filters;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class EncryptionFilter implements Filter{

	private final Logger log = LoggerFactory.getLogger(EncryptionFilter.class);
	
	FilterConfig config;  
	
	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		this.config=filterConfig;  
		log.info("EncryptionFilter Initialized");
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
	    HttpServletResponse resp = (HttpServletResponse) response;
	   
	    if((!req.getRequestURI().contains("/survey/sendMediaMsg") && !req.getRequestURI().contains("/survey/selectWhatsAppService")   && !req.getRequestURI().contains("whatsAIApp") && !req.getRequestURI().contains("whatsApp")  &&  !req.getRequestURI().contains("/survey/ivrSurvey")  && !req.getRequestURI().contains("/question")  && !req.getRequestURI().contains("saveResponseService") &&  !req.getRequestURI().contains("save_response") && !req.getRequestURI().contains("ussd") && !req.getRequestURI().contains("broadcastUploadSurveys")  && (!req.getRequestURI().contains("channel") ||  !req.getRequestURL().toString().contains("channel") )) && !"options".equalsIgnoreCase(req.getMethod()) && (req.getContentType() !=null && !req.getContentType().contains("multipart/form-data")))
        {
	    	 RequestWrapper requestWrapper = new RequestWrapper(req,resp);
		
		if(requestWrapper.getRedirectURL() != null)
				config.getServletContext().getRequestDispatcher(requestWrapper.getRedirectURL().toString()).forward(requestWrapper, response);
		else{
			resp.addHeader("auth-token", requestWrapper.getToken());
			chain.doFilter(requestWrapper, resp);
			}
		} else
            chain.doFilter(req, resp);
	   }
	

	@Override
	public void destroy() {
		
	}
}