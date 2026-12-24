package com.dure.imonitor.paymentgateway.service.impl;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;

import javax.net.ssl.HttpsURLConnection;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.dure.imonitor.core.constants.DashboardMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.master.model.MasterPaymentGatewayType;
import com.dure.imonitor.master.repos.MasterPaymentGatewayTypeRepository;
import com.dure.imonitor.paymentgateway.model.PaymentRequestInfo;
import com.dure.imonitor.paymentgateway.model.PaymentResultURL;
import com.dure.imonitor.paymentgateway.repos.PaymentRequestInfoRepository;
import com.dure.imonitor.paymentgateway.repos.PaymentRequestResultRepository;
import com.dure.imonitor.paymentgateway.request.PaymentRequest;
import com.dure.imonitor.paymentgateway.request.SaveNewPaymentGatewayModeRequest;
import com.dure.imonitor.paymentgateway.response.PaymentRequestResponse;
import com.dure.imonitor.paymentgateway.response.SaveNewPaymentGatewayModeResponse;
import com.dure.imonitor.paymentgateway.service.PaymentGatewayService;
import com.dure.imonitor.user.dto.UserDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import net.sf.json.JSONObject;

@Service
public class PaymentGatewayServiceImpl implements PaymentGatewayService{

    private static final Logger logger = LogManager.getLogger(PaymentGatewayServiceImpl.class);
    
    // communityMpesaConfiguration
	@Value("${mpesa.auth:null}")
	private String mpesaAuth;
	
	@Value("${mpesa.clientkey:null}")
	private String mpesaClientKey;
	
	@Value("${mpesa.clientsecret:null}")
	private String mpesaClientSecret;
	
	@Value("${mpesa.authentication.url:null}")
	private String mpesaAuthenticationURL;
	
	@Value("${mpesa.contenttype:null}")
	private String contenttype;
	
	@Value("${mpesa.payment.url:null}")
	private  String mpesaPaymentURL;
	
	@Value("${mpesa.shortcode:null}")
	private  String mpesaShortCode;
	
	@Value("${mpesa.credentials:null}")
	private  String mpesaCredentials;

	@Value("${mpesa.initiatorName:null}")
	private  String mpesaInitiatorName;
	
	@Value("${mpesa.result.url:null}")
	private  String mpesaResultURL;
	
	@Value("${mpesa.commandID:null}")
	private String mpesaCommandID;
	
	@Value("${mpesa.timeout.url:null}")
	private  String mpesaTimeoutURL;

	@Value("${mpesa.response:null}")
	private  String responseMessage;
	
	@Autowired
	private PaymentRequestInfoRepository paymentRequestInfoRepostiory;
	
	@Autowired
	private PaymentRequestResultRepository paymentRequestResultRepository;
	
	@Autowired
	private MasterPaymentGatewayTypeRepository masterPaymentGatewayTypeRepository;
	
	@Override
	public PaymentRequestResponse paymentRequest(PaymentRequest paymentRequest, UserDTO userDTO,HttpServletRequest httpservletRequest) {

		logger.info("PaymentGatewayServiceImpl - Inside paymentRequest method");

		try {
			PaymentRequestResponse paymentRequestResponse = b2crequest(paymentRequest, httpservletRequest);
			
			return paymentRequestResponse;

		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}
	
	
	
	private void databaseEntryForPaymentRequest(PaymentRequest paymentRequest,
			PaymentRequestResponse paymentRequestResponse) {

		
		PaymentRequestInfo paymentRequestInfo = new PaymentRequestInfo(
				SequenceGenerator.generateSequence(PaymentRequestInfo.SEQUENCE_NAME),
				paymentRequest.getPhoneNumber(),mpesaInitiatorName,mpesaCommandID,paymentRequest.getAmount(),paymentRequest.getRemark(),
				paymentRequestResponse.getConversationID(),paymentRequestResponse.getOriginatorConversationID(),paymentRequestResponse.getResponseCode(),paymentRequestResponse.getResponseDescription(),
				paymentRequestResponse.getRequestId(),paymentRequestResponse.getErrorCode(),paymentRequestResponse.getErrorMessage(),
				paymentRequestResponse.getResponseCode() != null ? "Success" : "Failure"
				);
		
		paymentRequestInfoRepostiory.save(paymentRequestInfo);
		
	}



	private  String authentication(HttpServletRequest request) throws IOException {

		String access_token = "";
		
		String authenticationURL = "https://sandbox.safaricom.co.ke/oauth/v1/generate?grant_type=client_credentials";
		
		URL obj = new URL(authenticationURL);
		
		HttpURLConnection connection = (HttpURLConnection) obj.openConnection();
		
		connection.setRequestProperty("authorization", mpesaAuth);
		
		connection.setRequestMethod("GET");
		
		int responseCode = connection.getResponseCode();
		
		logger.info("Response Code : " + responseCode);
		
		if (responseCode == HttpURLConnection.HTTP_OK) {
			BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
			String inputLine;
			StringBuffer response = new StringBuffer();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			
			logger.info(response.toString());
			
			JSONObject responseJson = JSONObject.fromObject(response.toString());
			
			access_token = String.valueOf(responseJson.get("access_token"));
			
		} else {
			logger.info("failed to authenticate the user");
			return "error";
		}
		return access_token;
	}
	
	@SneakyThrows
	private PaymentRequestResponse b2crequest(PaymentRequest paymentRequest,HttpServletRequest httpservletRequest) {

		PaymentRequestResponse paymentRequestResponse = new PaymentRequestResponse();

		try {
			
			String authenticationToken = "Bearer " +  authentication(httpservletRequest);
			
			logger.info("basic authentication token " + authenticationToken);

			if(!authenticationToken.contains("error")) {

			String paymentURL = "https://sandbox.safaricom.co.ke/mpesa/b2c/v1/paymentrequest";

			URL obj = new URL(paymentURL);
			
			HttpsURLConnection connection = (HttpsURLConnection) obj.openConnection();

			// add request header
			connection.setRequestMethod("POST");
			connection.setRequestProperty("Accept", "application/json");
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setRequestProperty("Authorization", authenticationToken);

			String[] split = paymentRequest.getAmount().split("\\.");
			String amount = split[0];
			
			String inputParams = "{\"InitiatorName\": "+mpesaInitiatorName+","
					+ " \"SecurityCredential\": "+mpesaCredentials+","
					+ "\"CommandID\": "+mpesaCommandID+","
					+ "\"Amount\":  \""+ amount + "\" ,"
					+ "\"PartyA\": "+mpesaShortCode+","
					+ "\"PartyB\": \""+ paymentRequest.getPhoneNumber()+"\","
					+ " \"Remarks\": \""+paymentRequest.getRemark()+"\","
					+ "\"QueueTimeOutURL\": "+mpesaTimeoutURL+","
					+ "\"ResultURL\": "+mpesaResultURL+","
					+  "\"Occasion\": \"\" }";
			
			connection.setDoOutput(true);
			DataOutputStream wr = new DataOutputStream(connection.getOutputStream());
			wr.writeBytes(inputParams);
			wr.flush();
			wr.close();

			int responseCode = connection.getResponseCode();
			logger.info("Input parameters : " + inputParams);
			logger.info("Response Code : " + responseCode);
			
			BufferedReader in;
			if(responseCode == 200)
			 in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
			else
			 in = new BufferedReader(new InputStreamReader(connection.getErrorStream())); 	
			
			String inputLine;
			StringBuffer response = new StringBuffer();

			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}
			in.close();
			
			JSONObject responseObj = JSONObject.fromObject(response.toString());
			
			logger.info("response JSON :" + responseObj);
			
			if (responseCode == 200) {
				paymentRequestResponse.setConversationID(responseObj.getString("ConversationID"));
				paymentRequestResponse.setOriginatorConversationID(responseObj.getString("OriginatorConversationID"));
				paymentRequestResponse.setResponseCode(responseObj.getString("ResponseCode"));
				paymentRequestResponse.setResponseDescription(responseMessage.replace("{0}", paymentRequest.getAmount()).replace("{1}", (paymentRequest.getUserName() != null && !paymentRequest.getUserName().isEmpty()) ? paymentRequest.getUserName().concat(", linked to") : "")
						.replace("{2}", paymentRequest.getPhoneNumber()));
			}else if(responseCode == 400) {
				paymentRequestResponse.setErrorCode(responseObj.getString("errorCode"));
				paymentRequestResponse.setErrorMessage(responseObj.getString("errorMessage"));
				paymentRequestResponse.setRequestId(responseObj.getString("requestId"));
			}
			
			databaseEntryForPaymentRequest(paymentRequest,paymentRequestResponse);

			}else
				throw new NotFoundException("Authentication failure");
					
		} catch (Exception e) {
			e.printStackTrace();
		}
		return paymentRequestResponse;

	
	}



	@Override
	public String paymentReqResponse(UserDTO userDTO, HttpServletRequest httpServletRequest,
			HttpServletResponse httpServletResponse) {
		
		logger.info("PaymentGatewayServiceImpl - Inside paymentReqResponse method");
		try {
			
			String response = getBody(httpServletRequest);
			JSONObject jsonObject = extractJson(response);
			JSONObject resultJson = (JSONObject) jsonObject.get("Result");
			
			logger.info("Response :"+resultJson);

			JSONObject resultParams = new JSONObject();
			if (resultJson.containsKey("ResultParameters")) 
				resultParams = (JSONObject) resultJson.get("ResultParameters");
			
			PaymentResultURL paymentResultURL = new PaymentResultURL(
					SequenceGenerator.generateSequence(PaymentResultURL.SEQUENCE_NAME),
					String.valueOf(resultJson.get("ConversationID")),
					String.valueOf(resultJson.get("OriginatorConversationID")), (String) resultJson.get("ResultDesc"),
					(Integer) resultJson.get("ResultCode"), String.valueOf(resultJson.get("TransactionID")),
					resultParams);	
			
			paymentRequestResultRepository.save(paymentResultURL);
			
			if((Integer) resultJson.get("ResultCode") == 0)
				return DashboardMessages.MPESA_PAYMENT_SUCCESS;
			else
				return DashboardMessages.MPESA_PAYMENT_FAILURE;
			
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}
	}
	
	private static String getBody(HttpServletRequest request) throws IOException {

	    String body = null;
	    StringBuilder stringBuilder = new StringBuilder();
	    BufferedReader bufferedReader = null;

	    try {
	        InputStream inputStream = request.getInputStream();
	        if (inputStream != null) {
	            bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
	            char[] charBuffer = new char[128];
	            int bytesRead = -1;
	            while ((bytesRead = bufferedReader.read(charBuffer)) > 0) {
	                stringBuilder.append(charBuffer, 0, bytesRead);
	            }
	        } else {
	            stringBuilder.append("");
	        }
	    } catch (IOException ex) {
	        throw ex;
	    } finally {
	        if (bufferedReader != null) {
	            try {
	                bufferedReader.close();
	            } catch (IOException ex) {
	                throw ex;
	            }
	        }
	    }

	    body = stringBuilder.toString();
	    return body;
	}
	
	private static JSONObject extractJson(String inputJsonString) {
		String jsonStringFormatted = "";
		String[] inputStringArray = inputJsonString.split("postData=");
		if (inputStringArray.length > 1) {
			try {
				jsonStringFormatted = URLDecoder.decode(inputStringArray[1], "UTF-8");
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
		} else {
			jsonStringFormatted = inputJsonString;
		}

		JSONObject temp = new JSONObject();
		temp.put("temp", jsonStringFormatted);
		return temp.getJSONObject("temp");
	}



	@Override
	public SaveNewPaymentGatewayModeResponse saveNewPaymentGatewayMode(
			SaveNewPaymentGatewayModeRequest saveNewPaymentGatewayModeRequest, UserDTO userDTO) {
		logger.info("PaymentGatewayServiceImpl - Inside saveNewPaymentGatewayMode method");
		try {

			MasterPaymentGatewayType saveMasterPaymentGatewayType = null;
			if (!masterPaymentGatewayTypeRepository.existsByPaymentGatewayNameAndPaymentGatewayTypeAndIsActive(
					saveNewPaymentGatewayModeRequest.getPaymentGatewayName(),
					saveNewPaymentGatewayModeRequest.getPaymentGatewayType(), true)) {
				saveMasterPaymentGatewayType = new MasterPaymentGatewayType(
						SequenceGenerator.generateSequence(MasterPaymentGatewayType.SEQUENCE_NAME),
						saveNewPaymentGatewayModeRequest.getPaymentGatewayType() != null
								? saveNewPaymentGatewayModeRequest.getPaymentGatewayType()
								: null,
						saveNewPaymentGatewayModeRequest.getPaymentGatewayName() != null
								? saveNewPaymentGatewayModeRequest.getPaymentGatewayName()
								: null,
						saveNewPaymentGatewayModeRequest.getPaymentGatewayShortName() != null
								? saveNewPaymentGatewayModeRequest.getPaymentGatewayShortName()
								: null,
						Boolean.TRUE);
			} else
				saveMasterPaymentGatewayType = masterPaymentGatewayTypeRepository
						.findByPaymentGatewayNameAndPaymentGatewayTypeAndIsActive(
								saveNewPaymentGatewayModeRequest.getPaymentGatewayName(),
								saveNewPaymentGatewayModeRequest.getPaymentGatewayType(), true);

			SaveNewPaymentGatewayModeResponse saveNewPaymentGatewayModeResponse = new SaveNewPaymentGatewayModeResponse();
			saveNewPaymentGatewayModeResponse.setId(saveMasterPaymentGatewayType.getId());
			saveNewPaymentGatewayModeResponse
					.setPaymentGatewayName(saveMasterPaymentGatewayType.getPaymentGatewayName() != null
							? saveMasterPaymentGatewayType.getPaymentGatewayName()
							: null);
			saveNewPaymentGatewayModeResponse
					.setPaymentGatewayShortName(saveMasterPaymentGatewayType.getPaymentGatewayShortName() != null
							? saveMasterPaymentGatewayType.getPaymentGatewayShortName()
							: null);
			saveNewPaymentGatewayModeResponse
					.setPaymentGatewayType(saveMasterPaymentGatewayType.getPaymentGatewayType() != null
							? saveMasterPaymentGatewayType.getPaymentGatewayType()
							: null);

			return saveNewPaymentGatewayModeResponse;
		} catch (BaseException e) {
			logger.error(e);
			throw e;

		} catch (Exception e) {
			logger.error(e);
			throw new InternalServerException();
		}

	}
}

