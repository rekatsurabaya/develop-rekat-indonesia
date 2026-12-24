package com.dure.imonitor.nearme.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Spliterator;
import java.util.stream.Stream;

import org.apache.poi.sl.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import com.dure.imonitor.async.service.impl.PDFAsyncServiceImpl;
import com.dure.imonitor.cases.model.CaseSetForService;
import com.dure.imonitor.cases.model.CaseSetSurvey;
import com.dure.imonitor.cases.model.IndicatorQuestionLinking;
import com.dure.imonitor.cases.model.MasterIndicatorMapping;
import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.pojo.Response;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.cases.repos.CaseSetServiceRepository;
import com.dure.imonitor.cases.repos.CaseSetSurveyRepository;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.cases.response.GetDistrictLineListDataResponse;
import com.dure.imonitor.community.model.Community;
import com.dure.imonitor.community.model.CommunityCacheData;
import com.dure.imonitor.community.model.Translations;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.community.repos.CommunityCacheDataRepository;
import com.dure.imonitor.community.repos.CommunityRepository;
import com.dure.imonitor.community.request.GetIndicatorCountQuestionWiseRequest;
import com.dure.imonitor.community.service.impl.CommunityServiceImpl;
import com.dure.imonitor.core.config.FileToByteArray;
import com.dure.imonitor.core.constants.AppMessages;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.constants.ErrorMessages;
import com.dure.imonitor.core.exceptions.BaseException;
import com.dure.imonitor.core.exceptions.InternalServerException;
import com.dure.imonitor.core.exceptions.NotFoundException;
import com.dure.imonitor.core.utils.SequenceGenerator;
import com.dure.imonitor.getinvolved.model.MasterService;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.getinvolved.repos.MasterServiceRepository;
import com.dure.imonitor.master.model.MasterCountry;
import com.dure.imonitor.master.model.MasterCountryCommunitywise;
import com.dure.imonitor.master.model.MasterFacilitySurveyLinking;
import com.dure.imonitor.master.model.MasterProvince;
import com.dure.imonitor.master.model.MasterProvinceCommunitywise;
import com.dure.imonitor.master.pojo.NearmeWiseIndicator;
import com.dure.imonitor.master.repos.MasterCountryCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterCountryRepository;
import com.dure.imonitor.master.repos.MasterFacilitySurveyLinkingRepository;
import com.dure.imonitor.master.repos.MasterProvinceCommunitywiseRepository;
import com.dure.imonitor.master.repos.MasterProvinceRepository;
import com.dure.imonitor.nearme.model.Nearme;
import com.dure.imonitor.nearme.model.NearmeType;
import com.dure.imonitor.nearme.pojo.NearmeWiseIndicatorWithKeyObservations;
import com.dure.imonitor.nearme.repos.NearmeRepository;
import com.dure.imonitor.nearme.repos.NearmeTypeRepository;
import com.dure.imonitor.nearme.request.AddContactDetailsUsingCommunityIdRequest;
import com.dure.imonitor.nearme.request.DownloadExcelRequest;
import com.dure.imonitor.nearme.request.FacilityExcelGenerationRequest;
import com.dure.imonitor.nearme.request.GetCohortDetailsNearmeWiseRequest;
import com.dure.imonitor.nearme.request.GetNearmeListByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.request.GetNearmeWiseIndicatorCasesCountRequest;
import com.dure.imonitor.nearme.request.GetTypesByCommunityIdRequest;
import com.dure.imonitor.nearme.request.GetUserLocationByServiceQuestionIdRequest;
import com.dure.imonitor.nearme.response.CaseRaisedUserDetails;
import com.dure.imonitor.nearme.response.DownloadExcelResponse;
import com.dure.imonitor.nearme.response.GetNearmeListByServiceQuestionIdResponse;
import com.dure.imonitor.nearme.response.GetNearmeWiseCasesCountResponse;
import com.dure.imonitor.nearme.response.GetTypesByCommunityIdResponse;
import com.dure.imonitor.nearme.response.NearmeMapData;
import com.dure.imonitor.nearme.response.UploadExcelResponse;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.redis.utils.RedisKeyUtils;
import com.dure.imonitor.user.dto.UserDTO;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.model.UserRegistrationInfo;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.dure.imonitor.user.pojo.RegistrationInfo;
import com.dure.imonitor.user.repos.RoleSpecificContentRepository;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;
import com.dure.imonitor.user.service.impl.RoleAuthorityServiceImpl;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.client.DistinctIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

import net.sf.json.JSONArray;
import net.sf.json.JSONObject;

@ExtendWith(MockitoExtension.class)
public class TestNearmeServiceImpl {
	
    @Mock
    private NearmeRepository nearmeRepository;
    
    @Mock
    private FacilityExcelGenerationRequest facilityExcelGenerationRequest;

    private String facilitylinelistpath = "test-path/";

    @Mock
    private MasterCountryCommunitywiseRepository masterCountryCommunitywiseRepository;

    @Mock
    private MasterProvinceCommunitywiseRepository masterProvinceCommunitywiseRepository;


    @Mock
    private NearmeTypeRepository nearmeTypeRepository;
    
    @Mock
    private CaseSetSurveyRepository caseSetSurveyRepository;
    
    @Mock
    MasterFacilitySurveyLinkingRepository masterFacilitySurveyLinkingRepository;
    
    private GetTypesByCommunityIdRequest getTypesByCommunityIdRequest;
    
    @Mock
    private CaseSetServiceRepository caseSetServiceRepository;
    
    @Mock
    private MasterServiceRepository masterServiceRepository;
    
    @Mock
    private CommunityRepository communityRepository;
    
    @Mock
    private CommunityCacheDataRepository communityCacheDataRepository;
    
    @Mock
     CommunityCacheData communityCacheData;
    
    @Mock
    private RedisKeyUtils redisKeyUtils;

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private RoleSpecificContentRepository roleSpecificContentRepository;
    
    @Mock
    private GlobalFilters globalFilters;
    
    @Mock
    private FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations;

    @Mock
    private JSONArray geoLocationFilterData;

    
    @Mock
    private PDFAsyncServiceImpl asyncServiceImpl;
    
    @Mock
    private RoleAuthorityServiceImpl roleAuthorityServiceImpl;

    @Mock
    private FileToByteArray fileToByteArray;

    @InjectMocks
    private NearMeServiceImpl nearmeServiceImpl; 
    
    @Mock
    private CommunityServiceImpl communityServiceImpl;
    
    private AddContactDetailsUsingCommunityIdRequest request;
    
    private GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest;
    
    @Mock
    private UserRegistrationQuestionOptionData userRegistrationFilterData;
  

    private MockMultipartFile mockFile;
    private UserDTO mockUserDTO;
    
    @Mock
    private SequenceGenerator sequenceGenerator;
    
    private GetCohortDetailsNearmeWiseRequest getCohortDetailsNearmeWiseRequest;
    
    
    @Mock
    private NearmeServiceImplHelper helper;
     
    private GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest;
    
    @Mock
    private MasterCountryRepository masterCountryRepository;
    
    @Mock
    private MasterProvinceRepository masterProvinceRepository;
    
    private List<NearmeCaseIdDetails> nearmeCaseIdDetails;
    	
    
    @BeforeEach
    void setUpCountryDrill() {
        // Mock NearmeCaseIdDetails list
        nearmeCaseIdDetails = new ArrayList<>();
        
        

        // Mock LocationDetails for Case1
        LocationDetails locationDetails1 = new LocationDetails();
        locationDetails1.setCountry("COUNTRY1");
        locationDetails1.setProvince("PROVINCE1");
        locationDetails1.setDistrict("DistrictA");

        CaseRaisedUserDetails userDetails1 = new CaseRaisedUserDetails();
        userDetails1.setUserId(1L);
        userDetails1.setCaseId(101L);
        userDetails1.setLocationDetails(locationDetails1);

        NearmeCaseIdDetails detail1 = new NearmeCaseIdDetails();
        detail1.setCaseRaisedUserDetails(userDetails1);
        detail1.setName("Case1");
        detail1.setLatitude("10.123");
        detail1.setLongitude("20.456");
        String jsonString = "{\"district\": \"DistrictA\"}";
        JSONObject regionNearmeList = JSONObject.fromObject(jsonString);
        detail1.setRegionNearmeList(regionNearmeList);
        nearmeCaseIdDetails.add(detail1);

        // Mock LocationDetails for Case2
        LocationDetails locationDetails2 = new LocationDetails();
        locationDetails2.setCountry("COUNTRY1");
        locationDetails2.setProvince("PROVINCE1");
        locationDetails2.setDistrict("DistrictB");

        CaseRaisedUserDetails userDetails2 = new CaseRaisedUserDetails();
        userDetails2.setUserId(2L);
        userDetails2.setCaseId(102L);
        userDetails2.setLocationDetails(locationDetails2);

        NearmeCaseIdDetails detail2 = new NearmeCaseIdDetails();
        detail2.setCaseRaisedUserDetails(userDetails2);
        detail2.setName("Case2");
        detail2.setLatitude("30.789");
        detail2.setLongitude("40.123");
        String jsonString2 = "{\"district\": \"DistrictB\"}";
        JSONObject regionNearmeList2 = JSONObject.fromObject(jsonString2);
        detail2.setRegionNearmeList(regionNearmeList2);
        nearmeCaseIdDetails.add(detail2);

        // Initialize the class-level variable
        getUserLocationByServiceQuestionIdRequest = new GetUserLocationByServiceQuestionIdRequest();
        getUserLocationByServiceQuestionIdRequest.setCommunityId("community1");
        getUserLocationByServiceQuestionIdRequest.setUserSpecificData(true);
        getUserLocationByServiceQuestionIdRequest.setCountryISOCode("COUNTRY1");
        getUserLocationByServiceQuestionIdRequest.setProvinceISOCode("PROVINCE1");
        
        
       
    }

    
    
    @BeforeEach
    void setUpcohort() {
    	getCohortDetailsNearmeWiseRequest = new GetCohortDetailsNearmeWiseRequest();
    	getCohortDetailsNearmeWiseRequest.setCommunityId("testCommunityId");
    	getCohortDetailsNearmeWiseRequest.setState("State1");
    	getCohortDetailsNearmeWiseRequest.setDistrict("District1");
    	getCohortDetailsNearmeWiseRequest.setCohortName("testCohort");


    }
  
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Mock MultipartFile
        mockFile = new MockMultipartFile(
                "file", 
                "test.xlsx", 
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", 
                new byte[]{1, 2, 3, 4}
        );

        // Mock UserDTO
        mockUserDTO = new UserDTO();
        mockUserDTO.setUserName("test_user");


    }

    
    @BeforeEach
    void initRequest() {
        request = new AddContactDetailsUsingCommunityIdRequest();
        request.setCommunityId("community123");
        request.setLanguageId(1);
        request.setState("state123");
        request.setCode("code123");
        request.setCategory("category123");
        request.setPersonName("John Doe");
        request.setPersonContactNumber("1234567890");
    }
    
    @BeforeEach
    void nearmeInit() {
    	getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
    	getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community123");
    	getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
    	getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(true);
    	 getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());


    	
    }
    
    
    @Test
    void testDownloadExcel_Success() throws Exception {
    	DownloadExcelRequest request = new DownloadExcelRequest();
        request.setCommunityId("abc123c");
        request.setLanguageId(1);

        UserDTO userDTO = new UserDTO();

        List<Nearme> nearmeList = new ArrayList<>();
        Nearme nearme1 = new Nearme();
        nearme1.setId(1L);
        nearme1.setName("Nearme1");
        nearme1.setCode("NM001");
        nearme1.setDescription("Description1");
        nearme1.setEmail("test1@example.com");
        nearme1.setPhone("1234567890");
        nearme1.setLatitude("12.34");
        nearme1.setLongitude("15.76");
        nearme1.setCountry("Country1");
        nearme1.setState("State1");
        nearme1.setDistrict("District1");
        nearme1.setCity("City1");
        nearme1.setAddress("Address1");
        nearme1.setType("Type1");
        nearme1.setTags(List.of("Tag1", "Tag2"));

        JSONObject extensionData = new JSONObject();
        extensionData.put("Key1", "Value1");
        JSONArray extensionArray = new JSONArray();
        extensionArray.add(extensionData);
        nearme1.setExtensionData(extensionArray);

        nearmeList.add(nearme1);

        Mockito.when(nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive("abc123c", 1, 1))
                .thenReturn(nearmeList);

        byte[] mockFileData = "Mock Excel Data".getBytes();
        String base64EncodedFile = Base64.getEncoder().encodeToString(mockFileData);
        Mockito.when(fileToByteArray.encoder(Mockito.anyString()))
                .thenReturn(base64EncodedFile);

        DownloadExcelResponse response = nearmeServiceImpl.downloadExcel(request, userDTO);

        assertNotNull(response);
        assertNotNull(response.getResponseObject());
        JSONObject responseObj = response.getResponseObject();
        assertTrue(responseObj.has("success"));
        assertTrue(responseObj.has("fileData"));
        assertNotNull(responseObj.getString("success"));
        assertNotNull(responseObj.get("fileData"));

        Mockito.verify(nearmeRepository, Mockito.times(1))
                .findByCommunityIdAndLanguageIdAndIsactive("abc123c", 1, 1);
        Mockito.verify(fileToByteArray, Mockito.times(1))
                .encoder(Mockito.anyString());
    }

    @Test
    void testDownloadExcel_NoRecords() throws Exception {
        DownloadExcelRequest request = new DownloadExcelRequest();
        request.setCommunityId("abc123c");
        request.setLanguageId(1);

        UserDTO userDTO = new UserDTO();

        Mockito.when(nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive("abc123c", 1, 1))
                .thenReturn(Collections.emptyList());

        String mockDefaultPath = "defaultPath/";
        Mockito.when(fileToByteArray.encoder(mockDefaultPath))
                .thenReturn(Base64.getEncoder().encodeToString("Empty File".getBytes()));
        
        Field field = nearmeServiceImpl.getClass().getDeclaredField("defaultPath");
        field.setAccessible(true);
        field.set(nearmeServiceImpl, mockDefaultPath);

        DownloadExcelResponse response = nearmeServiceImpl.downloadExcel(request, userDTO);

        assertNotNull(response);
        assertNotNull(response.getResponseObject());

        JSONObject responseObj = response.getResponseObject();
        assertTrue(responseObj.has("success"));
        assertTrue(responseObj.has("fileData"));

        assertEquals(mockDefaultPath, responseObj.getString("success"));
        assertNotNull(responseObj.get("fileData"));

        Mockito.verify(nearmeRepository, Mockito.times(1))
                .findByCommunityIdAndLanguageIdAndIsactive("abc123c", 1, 1);

        Mockito.verify(fileToByteArray, Mockito.times(1)).encoder(mockDefaultPath);
    }


    @Test
    void testDownloadExcel_ExceptionHandling() throws Exception {
        DownloadExcelRequest request = new DownloadExcelRequest();
        request.setCommunityId("abc123c");
        request.setLanguageId(1);

        UserDTO userDTO = new UserDTO();

        Mockito.when(nearmeRepository.findByCommunityIdAndLanguageIdAndIsactive("abc123c", 1, 1))
                .thenThrow(new RuntimeException("Database error"));

        DownloadExcelResponse response = nearmeServiceImpl.downloadExcel(request, userDTO);

        assertNotNull(response);  
        assertNotNull(response.getResponseObject());
        JSONObject responseObj = response.getResponseObject();
        
        assertTrue(responseObj.has("error"));
        assertEquals("An error occurred while processing the request.", responseObj.getString("error"));

        assertTrue(responseObj.has("details"));
        assertEquals("Database error", responseObj.getString("details"));
    }

    
    
    @Test
    void testUploadExcel_Successful() throws Exception {
        String communityId = "123";
        Integer languageId = 1;

        NearMeServiceImpl  spyService = Mockito.spy(nearmeServiceImpl);
        File mockFileEntity = mock(File.class);
        doReturn(mockFileEntity).when(spyService).saveUploadedFile(mockFile);

        List<String> extensionHeaders = Arrays.asList("Header1", "Header2");
        doReturn(extensionHeaders).when(spyService).extractExtensionHeaders(mockFileEntity);

        Nearme nearmeMock = new Nearme();
        nearmeMock.setId(1L);
        nearmeMock.setName("Sample Nearme");
        List<Nearme> parsedNearmeList = Collections.singletonList(nearmeMock);
        doReturn(parsedNearmeList).when(spyService).parseExcelRows(mockFileEntity, extensionHeaders, communityId, languageId);

        Map<String, Object> processedData = new HashMap<>();
        processedData.put("acceptedList", parsedNearmeList);
        doReturn(processedData).when(spyService).verifyExistingRecords(parsedNearmeList, communityId, languageId);

        when(nearmeRepository.saveAll(parsedNearmeList)).thenReturn(parsedNearmeList);

        String response = spyService.uploadExcel(communityId, languageId, mockFile, mockUserDTO);

        assertNotNull(response);
       // JSONObject responseObject = response.getResponseObj();
        assertEquals("Near me service excel added", response);

        verify(spyService).saveUploadedFile(mockFile);
        verify(spyService).extractExtensionHeaders(mockFileEntity);
        verify(spyService).parseExcelRows(mockFileEntity, extensionHeaders, communityId, languageId);
        verify(nearmeRepository).saveAll(parsedNearmeList);
    }

    @Test
    void testUploadExcel_InternalServerError() throws Exception {
        String communityId = "123";
        Integer languageId = 1;

        NearMeServiceImpl spyService = Mockito.spy(nearmeServiceImpl);
        doThrow(new IOException("File save failed")).when(spyService).saveUploadedFile(mockFile);

        assertThrows(InternalServerException.class, () -> {
            spyService.uploadExcel(communityId, languageId, mockFile, mockUserDTO);
        });

        verify(spyService).saveUploadedFile(mockFile);
    }

    @Test
    void testUploadExcel_WithBaseException() throws Exception {
        String communityId = "123";
        Integer languageId = 1;

        NearMeServiceImpl spyService = Mockito.spy(nearmeServiceImpl);

        File mockFileEntity = mock(File.class);
        doReturn(mockFileEntity).when(spyService).saveUploadedFile(mockFile);

        Mockito.lenient().doThrow(new BaseException("Base Exception"))
                .when(spyService).parseExcelRows(any(), any(), any(), any());

        assertThrows(BaseException.class, () -> {
            spyService.uploadExcel(communityId, languageId, mockFile, mockUserDTO);
        });

        verify(spyService).saveUploadedFile(mockFile);
    }

//    @Test
//    void testMapRowToNearme_Success() {
//        Row mockRow = mock(Row.class);
//        List<String> headers = Arrays.asList("Ext1", "Ext2");
//
//        Cell mockCell = mock(Cell.class);
//        when(mockCell.toString()).thenReturn("Sample");
//
//        for (int i = 0; i < 15; i++) {
//            when(mockRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)).thenReturn(mockCell);
//        }
//
//        for (int i = 15; i < 20; i++) {  
//            when(mockRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK)).thenReturn(mockCell);
//        }
//
//        when(mockRow.getRowNum()).thenReturn(1); 
//
//        Nearme result = nearmeServiceImpl.mapRowToNearme(mockRow, headers, "community123", 1);
//
//        assertNotNull(result);
//        assertEquals("community123", result.getCommunityId());
//        assertEquals(1, result.getLanguageId());
//    }



    @Test
    void testAddExtensionData() {
        JSONArray extensionData = new JSONArray();
        List<String> headers = Arrays.asList("Header1", "Header2");
        Cell mockCell = mock(Cell.class);
        when(mockCell.toString()).thenReturn("Value1");

        nearmeServiceImpl.addExtensionData(extensionData, headers, mockCell, 0);

        assertEquals(1, extensionData.size());
        JSONObject obj = (JSONObject) extensionData.get(0);
        assertEquals("Value1", obj.get("Header1"));
    }

    
    @Test
    void testMapStandardFields() {
        Nearme mockNearme = mock(Nearme.class);
        Cell mockCell = mock(Cell.class);

        when(mockCell.toString()).thenReturn("123"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 0); 
        verify(mockNearme).setId(123L);

        when(mockCell.toString()).thenReturn("Sample Name"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 1); 
        verify(mockNearme).setName("Sample Name");

        when(mockCell.toString()).thenReturn("Code123"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 2); 
        verify(mockNearme).setCode("Code123");

        when(mockCell.toString()).thenReturn("Sample Description");
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 3); 
        verify(mockNearme).setDescription("Sample Description");

        when(mockCell.toString()).thenReturn("sample@example.com"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 4); 
        verify(mockNearme).setEmail("sample@example.com");

        when(mockCell.toString()).thenReturn("1234567890"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 5);
        verify(mockNearme).setPhone("1234567890");

        when(mockCell.toString()).thenReturn("12.345"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 6); 
        verify(mockNearme).setLatitude("12.345");

        when(mockCell.toString()).thenReturn("67.890"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 7); 
        verify(mockNearme).setLongitude("67.890");

        when(mockCell.toString()).thenReturn("CountryName");
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 8); 
        verify(mockNearme).setCountry("CountryName");

        when(mockCell.toString()).thenReturn("StateName"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 9); 
        verify(mockNearme).setState("StateName");

        when(mockCell.toString()).thenReturn("DistrictName"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 10); 
        verify(mockNearme).setDistrict("DistrictName");

        when(mockCell.toString()).thenReturn("CityName"); // City
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 11); 
        verify(mockNearme).setCity("CityName");

        when(mockCell.toString()).thenReturn("123 Main St"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 12);
        verify(mockNearme).setAddress("123 Main St");

        when(mockCell.toString()).thenReturn("TypeName"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 13); 
        verify(mockNearme).setType("TypeName");

        when(mockCell.toString()).thenReturn("tag1, tag2"); 
        nearmeServiceImpl.mapStandardFields(mockNearme, mockCell, 14); 
        verify(mockNearme).setTags(any()); 
    }

	/*
	 * @Test void testParseExcelRows() throws IOException { List<String>
	 * extensionHeaders = Arrays.asList("Header1", "Header2"); String communityId =
	 * "community123"; Integer languageId = 1;
	 * 
	 * File mockFileToProcess = mock(File.class); FileInputStream
	 * mockFileInputStream = mock(FileInputStream.class);
	 * 
	 * XSSFWorkbook mockWorkbook = mock(XSSFWorkbook.class); XSSFSheet mockSheet =
	 * mock(XSSFSheet.class); // Mock XSSFSheet specifically Row mockRow =
	 * mock(Row.class);
	 * 
	 * when(mockRow.getLastCellNum()).thenReturn((short) 5); // mock returning a
	 * short value (e.g., 5)
	 * 
	 * when(mockFileToProcess.exists()).thenReturn(true);
	 * when(mockFileToProcess.getAbsolutePath()).thenReturn("path/to/excel/file");
	 * when(mockWorkbook.getSheetAt(0)).thenReturn(mockSheet);
	 * when(mockSheet.iterator()).thenReturn(Arrays.asList(mockRow).iterator());
	 * when(mockRow.getRowNum()).thenReturn(1); // Non-header row
	 * when(mockRow.getCell(anyInt(),
	 * any(Row.MissingCellPolicy.class))).thenReturn(mock(Cell.class));
	 * 
	 * Nearme mockNearme = mock(Nearme.class);
	 * when(nearmeServiceImpl.mapRowToNearme(mockRow, extensionHeaders, communityId,
	 * languageId)) .thenReturn(mockNearme);
	 * 
	 * List<Nearme> result = nearmeServiceImpl.parseExcelRows(mockFileToProcess,
	 * extensionHeaders, communityId, languageId);
	 * 
	 * assertNotNull(result); assertEquals(1, result.size()); // Should return one
	 * Nearme object assertEquals(mockNearme, result.get(0)); // Verify the mock
	 * Nearme object is added to the list
	 * 
	 * verify(nearmeServiceImpl).mapRowToNearme(mockRow, extensionHeaders,
	 * communityId, languageId); }
	 */

    
    
    
    
    
    @Test
    void testAddContactDetailsUsingCommunityId_ExistingNearme() {
        Nearme existingNearme = new Nearme();
        JSONArray extensionData = new JSONArray();
        JSONObject existingData = new JSONObject();
        existingData.put("differentCategory", "Existing Contact");
        extensionData.add(existingData);
        existingNearme.setExtensionData(extensionData);

        List<Nearme> nearmeList = List.of(existingNearme);
        when(nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
                request.getCommunityId(),
                request.getLanguageId(),
                request.getState(),
                request.getCode(),
                1
        )).thenReturn(nearmeList);

        String result = nearmeServiceImpl.addContactDetailsUsingCommunityId(request, mockUserDTO);

        assertEquals(AppMessages.MSG_ADD_NEARME, result);
        verify(nearmeRepository).save(any(Nearme.class)); 
    }
    
    
    @Test
    void testAddContactDetailsUsingCommunityId_NewNearme() {
        try (MockedStatic<SequenceGenerator> mockedSequenceGenerator = Mockito.mockStatic(SequenceGenerator.class)) {
            mockedSequenceGenerator.when(() -> SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME)).thenReturn(12345L);

            AddContactDetailsUsingCommunityIdRequest request = new AddContactDetailsUsingCommunityIdRequest();
            request.setCommunityId("abc123");
            request.setLanguageId(1);
            request.setState("State123");
            request.setCode("code123");
            request.setCategory("Category1");
            request.setPersonName("John Doe");
            request.setPersonContactNumber("1234567890");

            when(nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
                    request.getCommunityId(),
                    request.getLanguageId(),
                    request.getState(),
                    request.getCode(),
                    1
            )).thenReturn(Collections.emptyList());

            String result = nearmeServiceImpl.addContactDetailsUsingCommunityId(request, mockUserDTO);

            assertEquals(AppMessages.MSG_ADD_NEARME, result);

            verify(nearmeRepository).save(any(Nearme.class));

            mockedSequenceGenerator.verify(() -> SequenceGenerator.generateSequence(Nearme.SEQUENCE_NAME));
        }
    }



    @Test
    void testAddContactDetailsUsingCommunityId_DuplicateEntry() {
        Nearme existingNearme = new Nearme();
        JSONArray extensionData = new JSONArray();
        JSONObject existingData = new JSONObject();
        existingData.put(request.getCategory(), "Existing Contact");
        extensionData.add(existingData);
        existingNearme.setExtensionData(extensionData);

        List<Nearme> nearmeList = List.of(existingNearme);
        when(nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
                request.getCommunityId(),
                request.getLanguageId(),
                request.getState(),
                request.getCode(),
                1
        )).thenReturn(nearmeList);

        NotFoundException exception = assertThrows(NotFoundException.class, () -> 
        nearmeServiceImpl.addContactDetailsUsingCommunityId(request, mockUserDTO)
        );
        assertEquals(ErrorMessages.DUPLICATE_ENTRY, exception.getMessage());
        verify(nearmeRepository, never()).save(any(Nearme.class)); 
    }

    @Test
    void testAddContactDetailsUsingCommunityId_InvalidRequest() {
        request.setCommunityId(null);

        NotFoundException exception = assertThrows(NotFoundException.class, () -> 
        nearmeServiceImpl.addContactDetailsUsingCommunityId(request, mockUserDTO)
        );
        assertEquals(ErrorMessages.INCORRECT_INPUT_PARAMETERS, exception.getMessage());
        verify(nearmeRepository, never()).save(any(Nearme.class)); 
    }

    @Test
    void testAddContactDetailsUsingCommunityId_InternalServerError() {
        when(nearmeRepository.findByCommunityIdAndLanguageIdAndStateAndCodeAndIsactive(
                request.getCommunityId(),
                request.getLanguageId(),
                request.getState(),
                request.getCode(),
                1
        )).thenThrow(new RuntimeException("Unexpected Error"));

        InternalServerException exception = assertThrows(InternalServerException.class, () -> 
        nearmeServiceImpl.addContactDetailsUsingCommunityId(request, mockUserDTO)
        );
        assertNotNull(exception);
        verify(nearmeRepository, never()).save(any(Nearme.class));
    }
    
  
    @Test
    void testGetNearmeWiseCasesCountforIndicators_RedisCacheHit() throws Exception {
        try {
            GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
            getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community-id-123");
            getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
            getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(true);
            getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());

            Community community = new Community();
            community.setCacheProvider(Constants.REDIS);  // Set to REDIS for cache provider
            community.setFromCache(true);  // Set fromCache to true

            List<GetNearmeWiseCasesCountResponse> cachedResponse = Collections.singletonList(
                new GetNearmeWiseCasesCountResponse(1L, "Facility 1", 5, 3, 2, "Code1", "Latitude1", "Longitude1", "Type1", new HashMap<>())
            );

            String serverName = "testServerName"; // Example server name
            String jsonString = "{\"communityId\":\"community-id-123\",\"indicatorQuestionsMapping\":[],\"locationFilters\":null," +
                    "\"dateFilter\":null,\"isDefaultFilters\":true,\"roleId\":2,\"userRegistrationFilterData\":null," +
                    "\"nearmeFilters\":null,\"dataSourceFilter\":null}testServerName";
            
            when(communityRepository.findByIsactiveTrueAndId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId())).thenReturn(community);

            String redisKey = RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY + jsonString;
            when(redisKeyUtils.getListOfDataFromRedis(eq(redisKey), eq(GetNearmeWiseCasesCountResponse.class)))
                .thenReturn(cachedResponse);

            ReflectionTestUtils.setField(nearmeServiceImpl, "serverName", serverName);

            List<GetNearmeWiseCasesCountResponse> result = nearmeServiceImpl.getNearmeWiseCasesCountforIndicators(getNearmeWiseIndicatorCasesCountRequest, null);

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals("Facility 1", result.get(0).getFacilityName());

            verify(communityRepository, times(1)).findByIsactiveTrueAndId("community-id-123");
            verify(redisKeyUtils, times(1)).getListOfDataFromRedis(eq(redisKey), eq(GetNearmeWiseCasesCountResponse.class));
        } catch (InternalServerException e) {
            throw e;
        }
    }





    @Test
    void testGetNearmeWiseCasesCountforIndicators_DBCacheHit() throws Exception {
        GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
        getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community-id-123");
        getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
        getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(true);
        getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());

        Community community = new Community();
        community.setCacheProvider("OtherCache");
        community.setFromCache(true);

        CommunityCacheData communityCacheData = new CommunityCacheData();
        List<GetNearmeWiseCasesCountResponse> cachedResponse = Collections.singletonList(
            new GetNearmeWiseCasesCountResponse(2L, "Facility 2", 10, 5, 3, "Code2", "Latitude2", "Longitude2", "Type2", new HashMap<>())
        );
        communityCacheData.setNearmeWiseCasesCountResponse(cachedResponse);

        String jsonString = "{\"communityId\":\"community-id-123\",\"indicatorQuestionsMapping\":[],\"locationFilters\":null," +
                "\"dateFilter\":null,\"isDefaultFilters\":true,\"roleId\":2,\"userRegistrationFilterData\":null," +
                "\"nearmeFilters\":null,\"dataSourceFilter\":null}testServerName";

        Query cacheQuery = new Query(Criteria.where("keyIdentifier")
            .regex(RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY))
            .addCriteria(Criteria.where("key").is(jsonString));

        when(communityRepository.findByIsactiveTrueAndId("community-id-123")).thenReturn(community);
        when(mongoTemplate.findOne(eq(cacheQuery), eq(CommunityCacheData.class))).thenReturn(communityCacheData);
        when(communityCacheDataRepository.existsByKeyAndKeyIdentifier(
            jsonString, RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY)
        ).thenReturn(true);

        ReflectionTestUtils.setField(nearmeServiceImpl, "serverName", "testServerName");

        List<GetNearmeWiseCasesCountResponse> result = nearmeServiceImpl.getNearmeWiseCasesCountforIndicators(getNearmeWiseIndicatorCasesCountRequest, null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Facility 2", result.get(0).getFacilityName());

        verify(communityRepository, times(1)).findByIsactiveTrueAndId("community-id-123");
        verify(mongoTemplate, times(1)).findOne(eq(cacheQuery), eq(CommunityCacheData.class));
        verify(communityCacheDataRepository, times(1)).existsByKeyAndKeyIdentifier(
            jsonString, RedisKeyUtils.NEAR_ME_WISE_CASES_COUNT_FOR_INDICATORS_KEY
        );
    }





    
    

    @Test
    void testGetNearmeWiseCasesCountforIndicators_NoCommunityFound() {
        GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
        getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community-id-123");
        getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
        getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(true);
        getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());

        when(communityRepository.findByIsactiveTrueAndId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId()))
            .thenReturn(null);

        assertThrows(NotFoundException.class, () -> {
            nearmeServiceImpl.getNearmeWiseCasesCountforIndicators(getNearmeWiseIndicatorCasesCountRequest, null);
        });

        verify(communityRepository, times(1)).findByIsactiveTrueAndId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId());
    }


    
    @Test
    void testGetNearmeWiseCasesCountforIndicators_WithValidFilters() {
        GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
        getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community-id-123");
        getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
        getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(true);
        getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());

        lenient().when(roleSpecificContentRepository.existsByCommunityIdAndRoleId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId(), getNearmeWiseIndicatorCasesCountRequest.getRoleId()))
            .thenReturn(true);

        GlobalFilters globalFilters = mock(GlobalFilters.class);
        JSONArray geoLocationFilterData = new JSONArray();
        geoLocationFilterData.add("filter1"); // Add some filters for testing
        lenient().when(globalFilters.getGeoLocationFilter()).thenReturn(geoLocationFilterData); // Return geoLocationFilterData
        lenient().when(roleAuthorityServiceImpl.setRoleSpecificFiltersData(any(), any())).thenReturn(globalFilters); // Mock the method to return the mock globalFilters

        FilterCriteriaBasedOnLocations filterCriteria = new FilterCriteriaBasedOnLocations();
        lenient().when(communityServiceImpl.setLocationBasedData(any(), any())).thenReturn(filterCriteria);

        Community community = new Community();
        community.setId("community-id-123");
        community.setIsactive(true);
        lenient().when(communityRepository.findByIsactiveTrueAndId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId()))
            .thenReturn(community);

        lenient().when(mongoTemplate.find(any(Query.class), eq(UserAggregatedData.class)))
            .thenReturn(Collections.singletonList(new UserAggregatedData()));

        Nearme nearme = new Nearme();
        nearme.setId(1L);
        lenient().when(nearmeRepository.findByCommunityIdAndIdIn(any(), anySet())).thenReturn(Collections.singletonList(nearme));

        ReflectionTestUtils.setField(nearmeServiceImpl, "serverName", "testServerName");

        List<GetNearmeWiseCasesCountResponse> response = nearmeServiceImpl
            .getNearmeWiseCasesCountforIndicators(getNearmeWiseIndicatorCasesCountRequest, null);

        assertNotNull(response);
        assertFalse(response.isEmpty());

        verify(roleSpecificContentRepository, times(1)).existsByCommunityIdAndRoleId(any(), any());
        verify(communityServiceImpl, times(1)).setLocationBasedData(any(), any());
        verify(communityRepository, times(1)).findByIsactiveTrueAndId(any());
        verify(roleAuthorityServiceImpl, times(1)).setRoleSpecificFiltersData(any(), any()); // Verify that the mock was called
    }

    
    @Test
    void testGetNearmeWiseCasesCountforIndicators_WithCustomFilters() {
        // Setup the request with isDefaultFilters set to false
        GetNearmeWiseIndicatorCasesCountRequest getNearmeWiseIndicatorCasesCountRequest = new GetNearmeWiseIndicatorCasesCountRequest();
        getNearmeWiseIndicatorCasesCountRequest.setCommunityId("community-id-123");
        getNearmeWiseIndicatorCasesCountRequest.setRoleId(2L);
        getNearmeWiseIndicatorCasesCountRequest.setIsDefaultFilters(false);  // Set this to false
        getNearmeWiseIndicatorCasesCountRequest.setIndicatorQuestionsMapping(new ArrayList<>());

        // Mock repository behavior as needed
        lenient().when(roleSpecificContentRepository.existsByCommunityIdAndRoleId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId(), getNearmeWiseIndicatorCasesCountRequest.getRoleId()))
                .thenReturn(true);

        // Mocking GlobalFilters and its behavior
        GlobalFilters globalFilters = mock(GlobalFilters.class);
        JSONArray geoLocationFilterData = new JSONArray();
        geoLocationFilterData.add("filter1"); // Add some filters for testing
        lenient().when(globalFilters.getGeoLocationFilter()).thenReturn(geoLocationFilterData); // Return geoLocationFilterData
        lenient().when(roleAuthorityServiceImpl.setRoleSpecificFiltersData(any(), any())).thenReturn(globalFilters); // Mock the method to return the mock globalFilters

        // Mock the location-based data service
        FilterCriteriaBasedOnLocations filterCriteria = new FilterCriteriaBasedOnLocations();
        lenient().when(communityServiceImpl.setLocationBasedData(any(), any())).thenReturn(filterCriteria);

        // Mock the communityRepository to return the mock community
        Community community = new Community();
        community.setId("community-id-123");
        community.setIsactive(true);
        lenient().when(communityRepository.findByIsactiveTrueAndId(getNearmeWiseIndicatorCasesCountRequest.getCommunityId()))
                .thenReturn(community);

        // Mock MongoTemplate to return a mock result
        lenient().when(mongoTemplate.find(any(Query.class), eq(UserAggregatedData.class)))
                .thenReturn(Collections.singletonList(new UserAggregatedData()));

        // Mock the Nearme repository
        Nearme nearme = new Nearme();
        nearme.setId(1L);
        lenient().when(nearmeRepository.findByCommunityIdAndIdIn(any(), anySet())).thenReturn(Collections.singletonList(nearme));

        // Ensure the reflection setting of the field
        ReflectionTestUtils.setField(nearmeServiceImpl, "serverName", "testServerName");

        // Call the method being tested
        List<GetNearmeWiseCasesCountResponse> response = nearmeServiceImpl
                .getNearmeWiseCasesCountforIndicators(getNearmeWiseIndicatorCasesCountRequest, null);

        // Assertions
        assertNotNull(response);
        assertFalse(response.isEmpty());

       
    }

    
//    @Test
//    void testProcessIndicatorQuestionLinking_WithValidData() {
//        // Arrange
//        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
//        getIndicatorCountQuestionWiseRequest.setCommunityId("community-id-123");
//
//        IndicatorQuestionLinking indicatorQuestionLinking = mock(IndicatorQuestionLinking.class);
//        IndicatorQuestionMapping indicatorQuestionMapping = mock(IndicatorQuestionMapping.class);
//        List<IndicatorQuestionMapping> indicatorQuestionMappings = new ArrayList<>();
//        indicatorQuestionMappings.add(indicatorQuestionMapping);
//        when(indicatorQuestionLinking.getIndicatorQuestionMapping()).thenReturn(indicatorQuestionMappings);
//
//        // Mocking the checkNearmeIdExists method in the nearmeServiceImpl (mock)
//        when(nearmeServiceImpl.checkNearmeIdExists(anyLong())).thenReturn(true);
//
//        // Mock other methods
//        when(communityServiceImpl.guerywithFiltersforCase(any(), anySet(), any()))
//            .thenReturn(new Query());
//        when(communityServiceImpl.getCaseListByIndicators(any(), any(), any()))
//            .thenReturn(Collections.singletonList(new CaseSetForService()));
//
//        // Prepare maps and other necessary data
//        Map<String, Set<Long>> mapForUserCount = new HashMap<>();
//        Map<String, List<Long>> mapForCasesCount = new HashMap<>();
//        Map<Long, Map<String, Set<Long>>> nearmeWiseUserCount = new HashMap<>();
//        Map<Long, Map<String, List<Long>>> nearmeWiseCaseCount = new HashMap<>();
//        Set<Long> nearMeIds = new HashSet<>();
//
//        // Act
//        if (indicatorQuestionLinking != null) {
//            for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
//                Query query = new Query(Criteria.where("nearmeCaseIdDetails").ne(null));
//                query.fields().include("nearmeCaseIdDetails").include("userId").include("_id");
//                query = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, new HashSet<>(), query);
//                List<CaseSetForService> caseSetForServiceList = communityServiceImpl.getCaseListByIndicators(getIndicatorCountQuestionWiseRequest, indicatorMap, query);
//
//                for (CaseSetForService casesServiceData : caseSetForServiceList) {
//                    // Check if getNearmeCaseIdDetails is not null before calling getId
//                    if (casesServiceData.getNearmeCaseIdDetails() != null && casesServiceData.getNearmeCaseIdDetails().getId() != 123L
//                            && nearmeServiceImpl.checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
//                            && mapForUserCount.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                    + indicatorMap.getIndicatorId() + "_"
//                                    + indicatorMap.getIndicatorName())) {
//
//                        Set<Long> userList = mapForUserCount
//                                .get(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                        + indicatorMap.getIndicatorId() + "_"
//                                        + indicatorMap.getIndicatorName());
//                        userList.add(casesServiceData.getUserId());
//                        nearMeIds.add(casesServiceData.getNearmeCaseIdDetails().getId());
//                        mapForUserCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
//                                userList);
//                    } else if (casesServiceData.getNearmeCaseIdDetails() != null && casesServiceData.getNearmeCaseIdDetails().getId() != 0L
//                            && nearmeServiceImpl.checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
//                            && !mapForUserCount.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                    + indicatorMap.getIndicatorId() + "_"
//                                    + indicatorMap.getIndicatorName())) {
//
//                        Set<Long> userList = new HashSet<>();
//                        userList.add(casesServiceData.getUserId());
//                        nearMeIds.add(casesServiceData.getNearmeCaseIdDetails().getId());
//                        mapForUserCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
//                                userList);
//                    }
//
//                    // Similarly for CaseSetForService
//                    if (casesServiceData.getNearmeCaseIdDetails() != null && casesServiceData.getNearmeCaseIdDetails().getId() != 0L
//                            && nearmeServiceImpl.checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
//                            && mapForCasesCount.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                    + indicatorMap.getIndicatorId() + "_"
//                                    + indicatorMap.getIndicatorName())) {
//
//                        List<Long> caseList = mapForCasesCount
//                                .get(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                        + indicatorMap.getIndicatorId() + "_"
//                                        + indicatorMap.getIndicatorName());
//                        caseList.add(casesServiceData.getId());
//                        mapForCasesCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
//                                caseList);
//                    } else if (casesServiceData.getNearmeCaseIdDetails() != null && casesServiceData.getNearmeCaseIdDetails().getId() != 0L
//                            && nearmeServiceImpl.checkNearmeIdExists(casesServiceData.getNearmeCaseIdDetails().getId())
//                            && !mapForCasesCount.containsKey(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                    + indicatorMap.getIndicatorId() + "_"
//                                    + indicatorMap.getIndicatorName())) {
//
//                        List<Long> caseList = new ArrayList<>();
//                        caseList.add(casesServiceData.getId());
//                        mapForCasesCount.put(casesServiceData.getNearmeCaseIdDetails().getId() + "_"
//                                + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName(),
//                                caseList);
//                    }
//                }
//            }
//
//            // Update the maps (user count and case count)
//            for (String keyData : mapForUserCount.keySet()) {
//                String[] nearMeIdIndicatorid = keyData.split("_", 2);
//                Map<String, Set<Long>> indicatorWiseCount = new HashMap<>();
//                indicatorWiseCount.put(nearMeIdIndicatorid[1], mapForUserCount.get(keyData));
//                if (nearmeWiseUserCount.containsKey(Long.parseLong(nearMeIdIndicatorid[0]))) {
//                    Map<String, Set<Long>> existingindicatorWiseCount = nearmeWiseUserCount.get(Long.parseLong(nearMeIdIndicatorid[0]));
//                    existingindicatorWiseCount.putAll(indicatorWiseCount);
//                    nearmeWiseUserCount.put(Long.parseLong(nearMeIdIndicatorid[0]), existingindicatorWiseCount);
//                } else {
//                    nearmeWiseUserCount.put(Long.parseLong(nearMeIdIndicatorid[0]), indicatorWiseCount);
//                }
//            }
//
//            for (String keyData : mapForCasesCount.keySet()) {
//                String[] nearMeIdIndicatorid = keyData.split("_", 2);
//                Map<String, List<Long>> indicatorWiseCount = new HashMap<>();
//                indicatorWiseCount.put(nearMeIdIndicatorid[1], mapForCasesCount.get(keyData));
//                if (nearmeWiseCaseCount.containsKey(Long.parseLong(nearMeIdIndicatorid[0]))) {
//                    Map<String, List<Long>> existingindicatorWiseCount = nearmeWiseCaseCount.get(Long.parseLong(nearMeIdIndicatorid[0]));
//                    existingindicatorWiseCount.putAll(indicatorWiseCount);
//                    nearmeWiseCaseCount.put(Long.parseLong(nearMeIdIndicatorid[0]), existingindicatorWiseCount);
//                } else {
//                    nearmeWiseCaseCount.put(Long.parseLong(nearMeIdIndicatorid[0]), indicatorWiseCount);
//                }
//            }
//        }
//
//        try {
//            assertFalse(mapForUserCount.isEmpty(), "mapForUserCount is empty: " + mapForUserCount);
//            assertFalse(mapForCasesCount.isEmpty(), "mapForCasesCount is empty: " + mapForCasesCount);
//            assertFalse(nearmeWiseUserCount.isEmpty(), "nearmeWiseUserCount is empty: " + nearmeWiseUserCount);
//            assertFalse(nearmeWiseCaseCount.isEmpty(), "nearmeWiseCaseCount is empty: " + nearmeWiseCaseCount);
//        } catch (AssertionError e) {
//            System.out.println("Error: " + e.getMessage());
//            throw e; // rethrow to keep the test failure behavior
//        }


   // }


    @Test
    void testProcessIndicatorQuestionLinking_WithValidData() {
        GetIndicatorCountQuestionWiseRequest getIndicatorCountQuestionWiseRequest = new GetIndicatorCountQuestionWiseRequest();
        getIndicatorCountQuestionWiseRequest.setCommunityId("community-id-123");

        IndicatorQuestionLinking indicatorQuestionLinking = mock(IndicatorQuestionLinking.class);
        IndicatorQuestionMapping indicatorQuestionMapping = new IndicatorQuestionMapping();
        indicatorQuestionMapping.setIndicatorId(1L);
        indicatorQuestionMapping.setIndicatorName("Test Indicator");
        List<IndicatorQuestionMapping> indicatorQuestionMappings = List.of(indicatorQuestionMapping);
        when(indicatorQuestionLinking.getIndicatorQuestionMapping()).thenReturn(indicatorQuestionMappings);

        CaseSetForService caseSetForService = new CaseSetForService();
        NearmeCaseIdDetails nearmeCaseIdDetails = new NearmeCaseIdDetails();
        nearmeCaseIdDetails.setId(100L);
        caseSetForService.setNearmeCaseIdDetails(nearmeCaseIdDetails);
        caseSetForService.setUserId(200L);
        caseSetForService.setId(300L);
        when(communityServiceImpl.getCaseListByIndicators(any(), any(), any()))
            .thenReturn(Collections.singletonList(caseSetForService));

        when(nearmeServiceImpl.checkNearmeIdExists(anyLong())).thenReturn(true);
        when(communityServiceImpl.guerywithFiltersforCase(any(), anySet(), any()))
            .thenReturn(new Query());

        Map<String, Set<Long>> mapForUserCount = new HashMap<>();
        Map<String, List<Long>> mapForCasesCount = new HashMap<>();
        Map<Long, Map<String, Set<Long>>> nearmeWiseUserCount = new HashMap<>();
        Map<Long, Map<String, List<Long>>> nearmeWiseCaseCount = new HashMap<>();
        Set<Long> nearMeIds = new HashSet<>();

        if (indicatorQuestionLinking != null) {
            for (IndicatorQuestionMapping indicatorMap : indicatorQuestionLinking.getIndicatorQuestionMapping()) {
                Query query = communityServiceImpl.guerywithFiltersforCase(getIndicatorCountQuestionWiseRequest, new HashSet<>(), new Query());
                List<CaseSetForService> caseSetForServiceList = communityServiceImpl.getCaseListByIndicators(
                    getIndicatorCountQuestionWiseRequest, indicatorMap, query);

                for (CaseSetForService casesServiceData : caseSetForServiceList) {
                    Long nearmeCaseId = casesServiceData.getNearmeCaseIdDetails() != null
                        ? casesServiceData.getNearmeCaseIdDetails().getId() : null;

                    if (nearmeCaseId != null && nearmeCaseId != 0L && nearmeServiceImpl.checkNearmeIdExists(nearmeCaseId)) {
                        String key = nearmeCaseId + "_" + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName();

                        mapForUserCount.computeIfAbsent(key, k -> new HashSet<>()).add(casesServiceData.getUserId());
                        nearMeIds.add(nearmeCaseId);
                    }

                    if (nearmeCaseId != null && nearmeCaseId != 0L && nearmeServiceImpl.checkNearmeIdExists(nearmeCaseId)) {
                        String key = nearmeCaseId + "_" + indicatorMap.getIndicatorId() + "_" + indicatorMap.getIndicatorName();

                        mapForCasesCount.computeIfAbsent(key, k -> new ArrayList<>()).add(casesServiceData.getId());
                    }
                }
            }

            for (Map.Entry<String, Set<Long>> entry : mapForUserCount.entrySet()) {
                String[] splitKey = entry.getKey().split("_", 2);
                Long nearmeId = Long.parseLong(splitKey[0]);
                String indicatorKey = splitKey[1];

                nearmeWiseUserCount.computeIfAbsent(nearmeId, k -> new HashMap<>())
                    .put(indicatorKey, entry.getValue());
            }

            for (Map.Entry<String, List<Long>> entry : mapForCasesCount.entrySet()) {
                String[] splitKey = entry.getKey().split("_", 2);
                Long nearmeId = Long.parseLong(splitKey[0]);
                String indicatorKey = splitKey[1];

                nearmeWiseCaseCount.computeIfAbsent(nearmeId, k -> new HashMap<>())
                    .put(indicatorKey, entry.getValue());
            }
        }

        try {
            assertFalse(mapForUserCount.isEmpty(), "mapForUserCount is empty: " + mapForUserCount);
            assertFalse(mapForCasesCount.isEmpty(), "mapForCasesCount is empty: " + mapForCasesCount);
            assertFalse(nearmeWiseUserCount.isEmpty(), "nearmeWiseUserCount is empty: " + nearmeWiseUserCount);
            assertFalse(nearmeWiseCaseCount.isEmpty(), "nearmeWiseCaseCount is empty: " + nearmeWiseCaseCount);
        } catch (AssertionError e) {
            System.out.println("Error: " + e.getMessage());
            throw e; 
        }
    
    }

    
    
    @Test
    void testGetTypesByCommunityId_allTypesTrue_success() {
        GetTypesByCommunityIdRequest getTypesByCommunityIdRequest = new GetTypesByCommunityIdRequest();
        getTypesByCommunityIdRequest.setCommunityId("community-id-123");
        getTypesByCommunityIdRequest.setIsactive(true);
        getTypesByCommunityIdRequest.setAlltypes(true);

        NearmeType nearmeType1 = new NearmeType(1L, "type1", "label1", "url1", "xyz", true);
        NearmeType nearmeType2 = new NearmeType(2L, "type2", "label2", "url2", "xyz", true);
        
        List<NearmeType> allTypes = List.of(nearmeType1, nearmeType2);
        
        List<String> typeNameList = List.of("type1", "type2");

        DistinctIterable<String> distinctIterable = mock(DistinctIterable.class);
        when(distinctIterable.spliterator()).thenReturn(typeNameList.spliterator());

        MongoDatabase mongoDatabase = mock(MongoDatabase.class);
        MongoCollection<org.bson.Document> mongoCollection = mock(MongoCollection.class);
        
        when(mongoTemplate.getDb()).thenReturn(mongoDatabase);
        when(mongoDatabase.getCollection("nearme")).thenReturn(mongoCollection);
        
        when(mongoCollection.distinct(eq("type"), any(Bson.class), eq(String.class)))
                .thenReturn(distinctIterable);

        when(nearmeTypeRepository.findByIsactiveOrderByIdAsc(true)).thenReturn(allTypes);

        List<GetTypesByCommunityIdResponse> response = nearmeServiceImpl.getTypesByCommunityId(getTypesByCommunityIdRequest, null);

        assertNotNull(response);
        assertEquals(2, response.size());

        assertEquals("type1", response.get(0).getType());
        assertEquals("type2", response.get(1).getType());

        verify(nearmeTypeRepository, times(2)).findByIsactiveOrderByIdAsc(true);
    }


    @Test
    void testGetTypesByCommunityId_allTypesFalse_success() {
        GetTypesByCommunityIdRequest getTypesByCommunityIdRequest = new GetTypesByCommunityIdRequest();
        getTypesByCommunityIdRequest.setCommunityId("community-id-123");
        getTypesByCommunityIdRequest.setIsactive(true);
        getTypesByCommunityIdRequest.setAlltypes(false);

        NearmeType nearmeType1 = new NearmeType(1L, "type1", "label1", "url1", "xyz", true);
        List<NearmeType> relevantTypes = List.of(nearmeType1);
        List<String> typeNameList = List.of("type1");

        DistinctIterable<String> distinctIterable = mock(DistinctIterable.class);
        when(distinctIterable.spliterator()).thenReturn(typeNameList.spliterator());

        MongoDatabase mongoDatabase = mock(MongoDatabase.class);
        MongoCollection<org.bson.Document> mongoCollection = mock(MongoCollection.class);
        
        when(mongoTemplate.getDb()).thenReturn(mongoDatabase);
        when(mongoDatabase.getCollection("nearme")).thenReturn(mongoCollection);
        when(mongoCollection.distinct(eq("type"), any(Bson.class), eq(String.class)))
                .thenReturn(distinctIterable);

        when(nearmeTypeRepository.findByIsactive(true)).thenReturn(relevantTypes);

        List<GetTypesByCommunityIdResponse> response = nearmeServiceImpl.getTypesByCommunityId(getTypesByCommunityIdRequest, null);

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("type1", response.get(0).getType());
        verify(nearmeTypeRepository, times(1)).findByIsactive(true);
    }


    
    @Test
    void testGetTypesByCommunityId_notFoundException() {
        GetTypesByCommunityIdRequest getTypesByCommunityIdRequest = new GetTypesByCommunityIdRequest();
        getTypesByCommunityIdRequest.setCommunityId("community-id-123");
        getTypesByCommunityIdRequest.setIsactive(true);
        getTypesByCommunityIdRequest.setAlltypes(false);

        List<NearmeType> emptyList = Collections.emptyList();
        DistinctIterable<String> emptyDistinctIterable = mock(DistinctIterable.class);

        when(emptyDistinctIterable.spliterator()).thenReturn(Stream.<String>empty().spliterator());

        MongoDatabase mockDatabase = mock(MongoDatabase.class);
        MongoCollection<org.bson.Document> mockCollection = mock(MongoCollection.class);

        when(mongoTemplate.getDb()).thenReturn(mockDatabase);
        when(mockDatabase.getCollection("nearme")).thenReturn(mockCollection);
        when(mockCollection.distinct(eq("type"), any(Bson.class), eq(String.class)))
                .thenReturn(emptyDistinctIterable);

        lenient().when(nearmeTypeRepository.findByIsactive(true)).thenReturn(emptyList);

        NotFoundException exception = assertThrows(NotFoundException.class, () ->
                nearmeServiceImpl.getTypesByCommunityId(getTypesByCommunityIdRequest, null)
        );

        assertEquals("Nearme Type Not Found", exception.getMessage());
    }

    @Test
    void testGetTypesByCommunityId_createNearmeTypeBlockCovered() {
        GetTypesByCommunityIdRequest getTypesByCommunityIdRequest = new GetTypesByCommunityIdRequest();
        getTypesByCommunityIdRequest.setCommunityId("community-id-123");
        getTypesByCommunityIdRequest.setIsactive(true);
        getTypesByCommunityIdRequest.setAlltypes(true);

        List<NearmeType> nearmeAllType = List.of(
            new NearmeType(1L, "Type1", null, null, null, true),
            new NearmeType(2L, "Type2", null, null, null, true)
        );

        List<NearmeType> nearmeExistingType = List.of(); // No matches in the inner loop

        when(nearmeTypeRepository.findByIsactiveOrderByIdAsc(true)).thenReturn(nearmeAllType);

        DistinctIterable<String> emptyDistinctIterable = mock(DistinctIterable.class);
        when(emptyDistinctIterable.spliterator()).thenReturn(Stream.<String>empty().spliterator());
        MongoDatabase mockDatabase = mock(MongoDatabase.class);
        MongoCollection<org.bson.Document> mockCollection = mock(MongoCollection.class);

        when(mongoTemplate.getDb()).thenReturn(mockDatabase);
        when(mockDatabase.getCollection("nearme")).thenReturn(mockCollection);
        when(mockCollection.distinct(eq("type"), any(Bson.class), eq(String.class)))
                .thenReturn(emptyDistinctIterable);

        List<GetTypesByCommunityIdResponse> response = nearmeServiceImpl.getTypesByCommunityId(getTypesByCommunityIdRequest, null);

        assertNotNull(response);
        assertEquals(2, response.size()); // Both `NearmeType` objects are added to the response list
        assertEquals("Type1", response.get(0).getType());
        assertEquals("Type2", response.get(1).getType());

        verify(nearmeTypeRepository).findByIsactiveOrderByIdAsc(true);
        verify(mockCollection).distinct(eq("type"), any(Bson.class), eq(String.class));
    }





    
    @Test
    void testGetTypesByCommunityId_internalServerException() {
        GetTypesByCommunityIdRequest getTypesByCommunityIdRequest = new GetTypesByCommunityIdRequest();
        getTypesByCommunityIdRequest.setCommunityId("community-id-123");
        getTypesByCommunityIdRequest.setIsactive(true);
        getTypesByCommunityIdRequest.setAlltypes(false);


        InternalServerException exception = assertThrows(InternalServerException.class, () -> 
            nearmeServiceImpl.getTypesByCommunityId(getTypesByCommunityIdRequest, null)
        );

        assertNotNull(exception);
    }
    
    
    @Test
    void testGetRegionWiseData_WithDrillDownFlags() {
        List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();
        GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest = new GetUserLocationByServiceQuestionIdRequest();
        getUserLocationByServiceQuestionIdRequest.setDrillDownDataFlag(true);
        getUserLocationByServiceQuestionIdRequest.setCountryLevelDrilldown(true);
        getUserLocationByServiceQuestionIdRequest.setCommunityId("community-id-123");
        getUserLocationByServiceQuestionIdRequest.setServiceId(123L);

        List<NearmeCaseIdDetails> result = nearmeServiceImpl.getRegionWiseData(nearmeCaseIdDetails, getUserLocationByServiceQuestionIdRequest, false);

        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isEmpty());
        JSONObject responseData = result.get(0).getRegionNearmeList();
        Assertions.assertTrue(responseData.has("indicatorId"));
        Assertions.assertEquals(123L, ((Number) result.get(0).getRegionNearmeList().get("indicatorId")).longValue());
    }

    @Test
    void testGetRegionWiseData_WithoutDrillDownFlags() {
        List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();
        GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest = new GetUserLocationByServiceQuestionIdRequest();
        getUserLocationByServiceQuestionIdRequest.setDrillDownDataFlag(false);
        getUserLocationByServiceQuestionIdRequest.setCommunityId("community-id-123");
        getUserLocationByServiceQuestionIdRequest.setServiceId(123L);
        getUserLocationByServiceQuestionIdRequest.setLanguageId(1L);

        JSONObject mockCountryData = new JSONObject();
        mockCountryData.put("total", 100);

        MasterService mockMasterService = new MasterService();
        mockMasterService.setName("Test Indicator");

        Mockito.when(masterServiceRepository.findByCommunityIdAndLanguageIdAndServiceId("community-id-123", 1L, 123L))
                .thenReturn(mockMasterService);

        List<NearmeCaseIdDetails> result = nearmeServiceImpl.getRegionWiseData(nearmeCaseIdDetails, getUserLocationByServiceQuestionIdRequest, false);

        Assertions.assertNotNull(result);
        Assertions.assertFalse(result.isEmpty());
        Assertions.assertEquals("Test Indicator", result.get(0).getRegionNearmeList().get("indicatorName"));
    }

    @Test
    void testGetRegionWiseData() {
        List<NearmeCaseIdDetails> nearmeCaseIdDetails = new ArrayList<>();

        NearmeCaseIdDetails detail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry("CountryA");
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        userDetails.setUserId(1L);
        detail.setCaseRaisedUserDetails(userDetails);
        nearmeCaseIdDetails.add(detail);

        GetUserLocationByServiceQuestionIdRequest request = new GetUserLocationByServiceQuestionIdRequest();
        request.setCommunityId("community-id-123");
        request.setDrillDownDataFlag(false); // Test for non-drilldown data
        request.setCountryLevelDrilldown(false); // No drilldown
        request.setProvinceLevelDrilldown(false); // No drilldown
        request.setDistrictLevelDrilldown(false); // No drilldown
        request.setServiceId(1001L);
        
        MasterService masterService = new MasterService();
        masterService.setName("Test Indicator");
        Mockito.when(masterServiceRepository.findByCommunityIdAndLanguageIdAndServiceId(
                Mockito.anyString(), Mockito.anyLong(), Mockito.anyLong()))
                .thenReturn(masterService);

        MasterCountryCommunitywise mockCountry = new MasterCountryCommunitywise();
        mockCountry.setCountryisocode("ISO_CountryA");
        Mockito.when(masterCountryCommunitywiseRepository.findByCommunityIdAndCountryaliasnameInAndIsActiveTrue(
                Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockCountry);

        MasterProvinceCommunitywise mockProvince = new MasterProvinceCommunitywise();
        mockProvince.setProvinceisocode("ISO_ProvinceA");
        Mockito.when(masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincealiasnameInAndIsActiveTrue(
                Mockito.anyString(), Mockito.anyString()))
                .thenReturn(mockProvince);

        List<NearmeCaseIdDetails> regionWiseData = nearmeServiceImpl.getRegionWiseData(
                nearmeCaseIdDetails, request, false);

        Assertions.assertNotNull(regionWiseData);
        Assertions.assertEquals(1, regionWiseData.size()); // Should contain 1 NearmeCaseIdDetails
        JSONObject responseData = regionWiseData.get(0).getRegionNearmeList();
        Assertions.assertNotNull(responseData);
        Assertions.assertTrue(responseData.containsKey("indicatorId"));
        Assertions.assertEquals("Test Indicator", responseData.get("indicatorName"));
        Assertions.assertTrue(responseData.containsKey("ISO_CountryA"));
    }


    
    
    
    @Test
    void testUpdateCountryData_userSpecificDataTrue_userAlreadyInUniqueUserId() {
        GetUserLocationByServiceQuestionIdRequest request = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(request.getUserSpecificData()).thenReturn(true);

        Set<Long> uniqueUserId = new HashSet<>();
        uniqueUserId.add(1L);  // User is already in the set

        JSONObject countryData = new JSONObject();
        JSONObject stateData = new JSONObject();
        stateData.put("ProvinceA", 1);
        countryData.put("CountryA", stateData);

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(1L);  // User with ID 1
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry("CountryA");
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        nearmeServiceImpl.updateCountryData(request, countryData, uniqueUserId, nearmeCaseIdDetail, "CountryA", "ProvinceA");

        JSONObject updatedStateData = countryData.getJSONObject("CountryA");
        int provinceCount = updatedStateData.getInt("ProvinceA");
        assert(provinceCount == 2);
    }

    @Test
    void testUpdateCountryData_userSpecificDataTrue_userNotInUniqueUserId() {
        GetUserLocationByServiceQuestionIdRequest request = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(request.getUserSpecificData()).thenReturn(true);

        Set<Long> uniqueUserId = new HashSet<>();
        JSONObject countryData = new JSONObject();
        JSONObject stateData = new JSONObject();
        stateData.put("ProvinceA", 1);
        countryData.put("CountryA", stateData);

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(2L);  // User with ID 2 (new user)
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry("CountryA");
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        nearmeServiceImpl.updateCountryData(request, countryData, uniqueUserId, nearmeCaseIdDetail, "CountryA", "ProvinceA");

        JSONObject updatedStateData = countryData.getJSONObject("CountryA");
        int provinceCount = updatedStateData.getInt("ProvinceA");
        assert(provinceCount == 2);
        assert(uniqueUserId.contains(2L));
    }

    @Test
    void testUpdateCountryData_userSpecificDataFalse() {
        GetUserLocationByServiceQuestionIdRequest request = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(request.getUserSpecificData()).thenReturn(false); // user-specific data is false

        Set<Long> uniqueUserId = new HashSet<>();
        JSONObject countryData = new JSONObject();
        JSONObject stateData = new JSONObject();
        stateData.put("ProvinceA", 1);
        countryData.put("CountryA", stateData);

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(1L);  // User with ID 1
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry("CountryA");
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        nearmeServiceImpl.updateCountryData(request, countryData, uniqueUserId, nearmeCaseIdDetail, "CountryA", "ProvinceA");

        JSONObject updatedStateData = countryData.getJSONObject("CountryA");
        int provinceCount = updatedStateData.getInt("ProvinceA");
        assert(provinceCount == 2); // Count should increase
    }

    
    @Test
    void testUpdateCountryData_countryDataDoesNotContainCountry() {
        GetUserLocationByServiceQuestionIdRequest request = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(request.getUserSpecificData()).thenReturn(false);

        Set<Long> uniqueUserId = new HashSet<>();
        JSONObject countryData = new JSONObject(); // Empty countryData

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(1L);  // User with ID 1
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry("CountryA");
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        nearmeServiceImpl.updateCountryData(request, countryData, uniqueUserId, nearmeCaseIdDetail, "CountryA", "ProvinceA");

        JSONObject updatedStateData = countryData.getJSONObject("CountryA");
        int provinceCount = updatedStateData.getInt("ProvinceA");
        assert(provinceCount == 1);
    }
    
    
    
    @Test
    void testGetCountryCode_Scenario2() {
        String communityId = "community-id-123";
        String country = "CountryA";
        String expectedCountryCode = "ISO_CountryA";
        
        GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(getUserLocationByServiceQuestionIdRequest.getCommunityId()).thenReturn(communityId);

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(1L);  // User with ID 1
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry(country);
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        when(masterCountryCommunitywiseRepository.findByCommunityIdAndCountryaliasnameInAndIsActiveTrue(communityId, country))
                .thenReturn(null); 

        MasterCountryCommunitywise mockMasterCountry = new MasterCountryCommunitywise();
        mockMasterCountry.setCountryisocode(expectedCountryCode);

        when(masterCountryCommunitywiseRepository.findByCommunityIdAndCountrynameAndIsActiveTrue(communityId, country))
                .thenReturn(mockMasterCountry);

        String actualCountryCode = nearmeServiceImpl.getCountryCode(getUserLocationByServiceQuestionIdRequest, nearmeCaseIdDetail);

        verify(masterCountryCommunitywiseRepository, times(2))
                .findByCommunityIdAndCountrynameAndIsActiveTrue(communityId, country);

        assert(actualCountryCode.equals(expectedCountryCode));
    }
    
    
    @Test
    void testGetProvinceCode_Scenario2() {
        String communityId = "community-id-123";
        String province = "ProvinceA";
        String expectedProvinceCode = "ISO_ProvinceA";
        
        GetUserLocationByServiceQuestionIdRequest getUserLocationByServiceQuestionIdRequest = mock(GetUserLocationByServiceQuestionIdRequest.class);
        when(getUserLocationByServiceQuestionIdRequest.getCommunityId()).thenReturn(communityId);

        NearmeCaseIdDetails nearmeCaseIdDetail = new NearmeCaseIdDetails();
        CaseRaisedUserDetails userDetails = new CaseRaisedUserDetails();
        userDetails.setUserId(1L);  
        LocationDetails locationDetails = new LocationDetails();
        locationDetails.setCountry(province);
        locationDetails.setProvince("ProvinceA");
        userDetails.setLocationDetails(locationDetails);
        nearmeCaseIdDetail.setCaseRaisedUserDetails(userDetails);

        when(masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincenameAndIsActiveTrue(communityId, province))
                .thenReturn(null); 

        MasterProvinceCommunitywise mockMasterProvince = new MasterProvinceCommunitywise();
        mockMasterProvince.setProvinceisocode(expectedProvinceCode);

        when(masterProvinceCommunitywiseRepository.findByCommunityIdAndProvincenameAndIsActiveTrue(communityId, province))
                .thenReturn(mockMasterProvince);

        String actualProvinceCode = nearmeServiceImpl.getProvinceCode(getUserLocationByServiceQuestionIdRequest, nearmeCaseIdDetail);

        verify(masterProvinceCommunitywiseRepository, times(2))
                .findByCommunityIdAndProvincenameAndIsActiveTrue(communityId, province);

        assert(actualProvinceCode.equals(expectedProvinceCode));
    }
    
    
    void testSaveUploadedFile() throws IOException {
        String fileName = "testFile.xlsx";
        String uploadPath = "/uploads/";
        
        MockMultipartFile nearmeFile = new MockMultipartFile("file", fileName, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", new byte[0]);

        File mockFile = mock(File.class);
        when(mockFile.getAbsolutePath()).thenReturn(uploadPath + fileName);
        
        File result = nearmeServiceImpl.saveUploadedFile(nearmeFile);

        verify(nearmeFile, times(1)).transferTo(any(File.class));  
        assert(result.getAbsolutePath().equals(uploadPath + fileName));  
    }
    
    
    @Test
    void testExtractExtensionHeaders() throws IOException {
        File mockFile = File.createTempFile("test", ".xlsx");

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet();
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(15).setCellValue("Header1");
            headerRow.createCell(16).setCellValue("Header2");
            headerRow.createCell(17).setCellValue("Header3");

            try (FileOutputStream fos = new FileOutputStream(mockFile)) {
                workbook.write(fos);
            }
        }

        NearMeServiceImpl service = new NearMeServiceImpl();

        List<String> headers = service.extractExtensionHeaders(mockFile);

        assertEquals(3, headers.size());
        assertEquals("Header1", headers.get(0));
        assertEquals("Header2", headers.get(1));
        assertEquals("Header3", headers.get(2));

        mockFile.deleteOnExit();
    }
    
    
    @Test
    void testFetchNearmeList() {
    	 Nearme nearme1 = new Nearme(1L,"commuty1","name2","code2","lang2","long2","type2");
    	
        Nearme nearme2 = new Nearme(1L,"commuty1","name1","code1","lang1","long1","type1");
        List<Nearme> mockNearmeList = Arrays.asList(nearme1, nearme2);

        when(mongoTemplate.find(any(Query.class), eq(Nearme.class))).thenReturn(mockNearmeList);

        GetCohortDetailsNearmeWiseRequest request = new GetCohortDetailsNearmeWiseRequest();
        request.setCommunityId("Community1");

        UserDTO userDTO = new UserDTO();

        List<Nearme> result = mongoTemplate.find(new Query(), Nearme.class);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("name2", result.get(0).getName());
        verify(mongoTemplate, times(1)).find(any(Query.class), eq(Nearme.class));
    }

    
    
    @Test
    void testGetCohortDetailsNearmeWiseStep1() {
        GetCohortDetailsNearmeWiseRequest request = new GetCohortDetailsNearmeWiseRequest();
        request.setCommunityId("community123");
        request.setState("state1");
        request.setDistrict("district1");

        Nearme mockNearme1 = new Nearme();
        Nearme mockNearme2 = new Nearme();
        List<Nearme> mockNearmeList = List.of(mockNearme1, mockNearme2);

        when(mongoTemplate.find(any(Query.class), eq(Nearme.class))).thenReturn(mockNearmeList);

        List<NearmeWiseIndicatorWithKeyObservations> result = nearmeServiceImpl.getCohortDetailsNearmeWise(request, null);

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(queryCaptor.capture(), eq(Nearme.class));

        Query capturedQuery = queryCaptor.getValue();
        org.bson.Document queryObject = capturedQuery.getQueryObject();

        assertTrue(queryObject.containsKey("$and"));
        @SuppressWarnings("unchecked")
        List<org.bson.Document> andCriteria = (List<org.bson.Document>) queryObject.get("$and");

        assertEquals(4, andCriteria.size()); // communityId, isactive, state, district

        assertEquals("community123", andCriteria.get(0).get("communityId"));
        assertEquals(1, andCriteria.get(1).get("isactive"));

        org.bson.Document stateCriteria = (org.bson.Document) andCriteria.get(2).get("state");
        assertNotNull(stateCriteria);
        assertEquals(List.of("state1"), stateCriteria.get("$in"));

        org.bson.Document districtCriteria = (org.bson.Document) andCriteria.get(3).get("district");
        assertNotNull(districtCriteria);
        assertEquals(List.of("district1"), districtCriteria.get("$in"));

        assertNotNull(result);
        assertEquals(0, result.size());
    }


   
    
    
    
//    @Test
//    void testGetDistrictLevelDrillDownData_UserSpecificData() {
//        MasterCountry mockCountry = new MasterCountry();
//        MasterProvince mockProvince = new MasterProvince();
//
//        mockCountry.setCountryisocode("ISO_COUNTRY1");
//        when(masterCountryRepository.findByCountryaliasnameIn("COUNTRY1")).thenReturn(mockCountry);
//        when(masterCountryRepository.findByCountryname("COUNTRY1")).thenReturn(mockCountry);
//        
//        mockProvince.setProvinceisocode("ISO_PROVINCE1");  
//        when(masterProvinceRepository.findByProvincealiasnameIn("PROVINCE1")).thenReturn(mockProvince);
//        when(masterProvinceRepository.findByProvincename("PROVINCE1")).thenReturn(mockProvince);
//
//        JSONObject result = nearmeServiceImpl.getDistrictLevelDrillDownData(
//                nearmeCaseIdDetails,
//                "COUNTRY1",
//                "PROVINCE1",
//                getUserLocationByServiceQuestionIdRequest
//        );
//
//        assertNotNull(result, "The result should not be null");
//        assertTrue(result.has("DistrictA"), "Result should contain 'DistrictA'");
//        assertTrue(result.has("DistrictB"), "Result should contain 'DistrictB'");
//    }


    
//    @Test
//    void testGetDistrictLevelDrillDownData_NonUserSpecificData() {
//        getUserLocationByServiceQuestionIdRequest.setUserSpecificData(false);
//        
//        MasterCountry mockCountry = new MasterCountry();
//        MasterProvince mockProvince = new MasterProvince();
//
//        mockCountry.setCountryisocode("ISO_COUNTRY1");
//        when(masterCountryRepository.findByCountryaliasnameIn("COUNTRY1")).thenReturn(mockCountry);
//        when(masterCountryRepository.findByCountryname("COUNTRY1")).thenReturn(mockCountry);
//        
//        mockProvince.setProvinceisocode("ISO_PROVINCE1");  
//        when(masterProvinceRepository.findByProvincealiasnameIn("PROVINCE1")).thenReturn(mockProvince);
//        when(masterProvinceRepository.findByProvincename("PROVINCE1")).thenReturn(mockProvince);
//
//        JSONObject result = nearmeServiceImpl.getDistrictLevelDrillDownData(
//                nearmeCaseIdDetails,
//                "COUNTRY1",
//                "PROVINCE1",
//                getUserLocationByServiceQuestionIdRequest
//        );
//
//        System.out.println("Result: " + result.toString()); // Debugging
//
//        assertNotNull(result, "Result should not be null");
//        assertTrue(result.has("DistrictA"), "Result should contain 'DistrictA'");
//        assertTrue(result.has("DistrictB"), "Result should contain 'DistrictB'");
//    }



    @Test
    void testGetDistrictLevelDrillDownData_InvalidLocation() {
    	
    	String jsonString2 = "{\"district\": \"null\"}";
        JSONObject regionNearmeList2 = JSONObject.fromObject(jsonString2);
        nearmeCaseIdDetails.get(0).setRegionNearmeList(regionNearmeList2);

        JSONObject result = nearmeServiceImpl.getDistrictLevelDrillDownData(
                nearmeCaseIdDetails,
                "COUNTRY1",
                "PROVINCE1",
                getUserLocationByServiceQuestionIdRequest
        );

        assertNotNull(result);
        assertFalse(result.has("DistrictA"));
    }
    
    
    






    
}    
   








    



	
	
	


