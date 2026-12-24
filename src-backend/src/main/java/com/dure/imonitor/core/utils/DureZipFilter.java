package com.dure.imonitor.core.utils;

import java.io.IOException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class DureZipFilter implements Filter
{
	private static final Log LOG = LogFactory
			.getLog(DureZipFilter.class);
	
	
	
	
	/*private String normalize(String value)
	   {
	      StringBuffer sb = new StringBuffer();
	      for (int i = 0; i < value.length(); i++) {
	         char c = value.charAt(i);
	         sb.append(c);
	         if (c == ';')
	            sb.append("<br>");
	      }
	      return sb.toString();
	   }
	   */
	
    @Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
    {
    	HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String acceptEncoding = ((HttpServletRequest) httpRequest).getHeader("Accept-Encoding");
       
        /*
        System.out.println(" ***************************");
        Enumeration eNames = httpRequest.getHeaderNames();
        while (eNames.hasMoreElements()) {
           String name = (String) eNames.nextElement();
           String value = normalize(httpRequest.getHeader(name));
           System.out.println("Header Names "+name +"   Value: "+value);
        }
        */
       
        LOG.info(" **********  doFilter  acceptEncoding -> "+acceptEncoding);
        
        if (acceptEncoding != null)
        {
        	 LOG.info("Processing GZIPFilter");
        	 
            //searching for 'gzip' in ACCEPT_ENCODING header
            if (acceptEncoding.indexOf("gzip") >= 0)
            {
                GZIPResponseWrapper gzipResponse = new GZIPResponseWrapper(httpResponse);
                 chain.doFilter(request, gzipResponse);
                 gzipResponse.finishResponse();
                 return;
            }
            }
            chain.doFilter(request, response);
        }

	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		// TODO Auto-generated method stub
		
	}

}
