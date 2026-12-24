package com.dure.imonitor.core.utils;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Scope;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.stereotype.Component;

import com.dure.imonitor.core.dto.MailUtilityDTO;

import jakarta.annotation.PostConstruct;


@Component
@Scope("singleton")
public class DureContextListenerImpl implements IDureContextListener {
	
	private static final Log logger = LogFactory.getLog(DureContextListenerImpl.class);
	
	@Value("${email.servernotification.subject}")
	private String serverNotificationSubject;

	@Value("${email.servernotification.from}")
	private String mailFrom;

	@Value("${email.servernotification.footer}")
	private String mailFooter;

	@Value("${email.servernotification.body}")
	private String mailBody;
	
	@Value("${email.servernotification.to}")
	private String mailTo;
	
	@Value("${email.servernotification.cc}")
	private String mailCC;
	
	@Autowired
	private SendGridMailUtility sendgridMailUtility;
	
	private ApplicationContext context;

	public ApplicationContext getContext() {
		return context;
	}

	public void setContext(ApplicationContext context) {
		this.context = context;
	}

	public static int count = 0;

	@PostConstruct
	public void initialize() {
		
		if (count == 0) {
			
			notifyServerStatusChange("UP");
			
			count++;
		}
	}

	@Override
	public void onApplicationEvent(ApplicationEvent event) {

		boolean condition = event instanceof ContextClosedEvent && count == 1;
		if (condition) {

		notifyServerStatusChange("DOWN");
		count++;
		}
	}

	@Override
	public void setApplicationContext(ApplicationContext applicationContext) {
		
		this.context = applicationContext;

		((AbstractApplicationContext) context).registerShutdownHook();
		
	}

	private void notifyServerStatusChange(String status) {

		try {
			
		if(!serverNotificationSubject.contains("Local Server")) {	
			String body = mailBody.replace("{0}", status).replace("{1}",CommonUtils.getCurrentDate().toString())
					+ mailFooter;
			
			MailUtilityDTO mailUtilityDTO = new MailUtilityDTO(mailFrom, mailTo, mailCC,
					serverNotificationSubject, body);
		
			logger.info("----------------- iMonitor Server Status : "+ status);
			
			sendgridMailUtility.sendEmail(mailUtilityDTO);
		}
			
		} catch (Exception e) {
			logger.error(e.getMessage(), e);
			e.printStackTrace();
		}
	}

}