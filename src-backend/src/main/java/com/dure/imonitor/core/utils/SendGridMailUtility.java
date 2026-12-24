package com.dure.imonitor.core.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.apache.commons.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.dto.MailUtilityDTO;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Attachments;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import com.sun.mail.util.MailSSLSocketFactory;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;



@Service
public class SendGridMailUtility {
	
	
	@Value("${sendgrid.api.key}")
	private String sendgridAPIKey;
	
	@Value("${mailutility.host}")
	private String hostAddress;
	
	@Value("${mailutility.port}")
	private String port;
	
	@Value("${mailutility.flag}")
	private String flag;
	
	@Value("${mailutility.password}")
	private String password;

	public String sendEmail(MailUtilityDTO mailUtilityDTO) throws Exception {
		
		String result = null;
		
		try {
		if("SMTP".equalsIgnoreCase(flag)) {
			result = sendEmailViaSMTP(mailUtilityDTO);
		}else {
			
			result = sendEmailViaSendGrid(mailUtilityDTO);
			
		}}catch (Exception ex) {
			throw ex;
		}
		return result;
	}

	public String sendEmailViaSendGrid(MailUtilityDTO mailUtilityDTO) throws IOException {
		String toAddress = mailUtilityDTO.getToAddress();
		String ccAddress = mailUtilityDTO.getCcAddress();
		String bccAddress = mailUtilityDTO.getBccAddress();
		String subject = mailUtilityDTO.getSubject();
		String body = mailUtilityDTO.getBody();
		File[] files = mailUtilityDTO.getFiles();
		String responseStatus = null;
		
		SendGrid ss = getSendGrid(sendgridAPIKey);

		Mail mail = new Mail();
		Email sendgridFrom = new Email();

		if (mailUtilityDTO.getFromAddress() != null)
			sendgridFrom = new Email(mailUtilityDTO.getFromAddress());
		else
			sendgridFrom = new Email("imonitornextgen@duretechnologies.com");

		mail.setFrom(sendgridFrom);

		List<String> toEmail = Arrays.asList(toAddress.split(","));
		List<String> ccEmail = new ArrayList<String>();
		List<String> bccEmail = new ArrayList<String>();

		if (ccAddress != null)
			ccEmail = Arrays.asList(ccAddress.split(","));
		
		if(bccAddress != null)
			bccEmail = Arrays.asList(bccAddress.split(","));

		Personalization personalization = new Personalization();
		

		Email to = new Email();
		for (String str : toEmail) {
			to.setEmail(str);
			personalization.addTo(to);
		}

		Email cc = new Email();
		for (String str : ccEmail) {
			cc.setEmail(str);
			personalization.addCc(cc);
		}
		
		Email bcc = new Email();
		for (String str : bccEmail) {
			bcc.setEmail(str);
			personalization.addBcc(bcc);
		}

		personalization.setSubject(subject);
		mail.addPersonalization(personalization);
		Content content = new Content();

		content.setType("text/html");
		content.setValue(body);
		mail.addContent(content);

		boolean condition = files != null && files.length > 0 && files != null;
		if (condition) {
			for (File file : files) {
				if (file != null) {
					byte[] filedata = org.apache.commons.io.IOUtils.toByteArray(new FileInputStream(file));
					Base64 x = new Base64();
					String imageDataString = x.encodeAsString(filedata);

					Attachments attachment = new Attachments();
					attachment.setContent(imageDataString);
					attachment.setType("application/xlsx");
					attachment.setFilename(file.getName());
					attachment.setDisposition("attachment");
					// attachments.setContentId("Balance Sheet");
					mail.addAttachments(attachment);
				}
			}
		}

		Request request = new Request();
		try {
			request.setMethod(Method.POST);
			request.setEndpoint("mail/send");
			request.setBody(mail.build());
			Response response = ss.api(request);
			System.out.println(response.getStatusCode());
			System.out.println(response.getBody());
			System.out.println(response.getHeaders());
			Object responseObj = Integer.valueOf(response.getStatusCode());
			responseStatus = responseObj.toString();
		} catch (IOException ex) {
			throw ex;
		}
		return responseStatus;
	}

	public SendGrid getSendGrid(String sendGridAPIKey) {
		return new SendGrid(sendGridAPIKey);
	}
	
	
	
	public String sendEmailViaSMTP(MailUtilityDTO mailUtilityDTO) throws GeneralSecurityException, IOException  {
		
		// Mention the Recipient's email address
        String to = mailUtilityDTO.getToAddress();

        // Mention the Sender's email address
        String from = mailUtilityDTO.getFromAddress();

        // Mention the SMTP server address. Below Gmail's SMTP server is being used to send email
        String host = hostAddress;

        MailSSLSocketFactory sf = new MailSSLSocketFactory();
        sf.setTrustAllHosts(true);
        // or
        // sf.setTrustedHosts(new String[] { "my-server" });  

        // Get system properties
        Properties properties = System.getProperties();

        // Setup mail server
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", port);
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.ssl.protocols", "TLSv1.2");        
        properties.put("mail.smtp.ssl.socketFactory", sf);
        // Get the Session object.// and pass username and password
        Session session = Session.getInstance(properties, new jakarta.mail.Authenticator() {

            @Override
			protected PasswordAuthentication getPasswordAuthentication() {

                return new PasswordAuthentication(from, password);

            }

        });

        // Used to debug SMTP issues
        session.setDebug(true);

        try {
            // Create a default MimeMessage object.
            MimeMessage message = new MimeMessage(session);

            // Set From: header field of the header.
            message.setFrom(new InternetAddress(from));

            // Set To: header field of the header.
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            
            //Set CC
            if(mailUtilityDTO.getCcAddress() != null) { 
            String cc = mailUtilityDTO.getCcAddress();
             message.addRecipient(Message.RecipientType.CC, new InternetAddress(cc));
            }

            // Set Subject: header field
            message.setSubject(mailUtilityDTO.getSubject());

            // Now set the actual message
            //message.setText(mailUtilityDTO.getBody());
            String plainTextBody=convertHtmlToPlainText(mailUtilityDTO.getBody());
            
            //Set Files
            if(mailUtilityDTO.getFiles() != null && mailUtilityDTO.getFiles().length > 0) {
                File[] files = mailUtilityDTO.getFiles();

                Multipart multipart = new MimeMultipart();
                MimeBodyPart messageBodyPart = new MimeBodyPart();
                messageBodyPart.setText(plainTextBody);   // <-- add this line
                multipart.addBodyPart(messageBodyPart);

                boolean condition = files.length > 0;
                if(condition) {
                    for (File file : files) {
                        if (file != null) {
                            MimeBodyPart attachmentPart = new MimeBodyPart();
                            attachmentPart.attachFile(file);
                            multipart.addBodyPart(attachmentPart);
                        }
                    }
                }

                message.setContent(multipart);
            } else {
                message.setText(plainTextBody);
            }

            System.out.println("sending...");
            // Send message
            Transport.send(message);
            System.out.println("Sent message successfully....");
        } catch (MessagingException mex) {
            mex.printStackTrace();
        }return "Message Sent";
}
	private String convertHtmlToPlainText(String html) {
	    if (html == null) return null;
	    return html
	        .replaceAll("(?i)<br\\s*/?>", "\n")
	        .replaceAll("(?i)</p>", "\n\n")
	        .replaceAll("(?i)<p[^>]*>", "")
	        .replaceAll("(?i)<a[^>]*href=\"([^\"]*)\"[^>]*>.*?</a>", "$1")
	        .replaceAll("<[^>]+>", "")
	        .replaceAll("\n{3,}", "\n\n")
	        .trim();
	}
	
}