package com.dure.imonitor.cases.constants;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class CellStyleConstantsTest {


    @Test
    void testAllConstants() {
        assertEquals("dd-MMM-yy", CellStyleConstants.DATE_FORMAT);
        assertEquals("Issue ID", CellStyleConstants.ISSUE_ID);
        assertEquals("UserId", CellStyleConstants.USER_ID);
        assertEquals("HealthWorkerId", CellStyleConstants.HEALTH_WORKER_ID);
        assertEquals("HealthWorkerUserName", CellStyleConstants.HEALTH_WORKER_USER_NAME);
        assertEquals("Reported Date", CellStyleConstants.REPORTED_DATE);
        assertEquals("Validation Date", CellStyleConstants.VALIDATION_DATE);
        assertEquals("Case Closure Date", CellStyleConstants.CASE_CLOSURE_DATE);
        assertEquals("Issue Name", CellStyleConstants.ISSUE_NAME);
        assertEquals("Channel Type", CellStyleConstants.CHANNEL_TYPE);
        assertEquals("Address", CellStyleConstants.ADDRESS);
        assertEquals("Case Raised Province", CellStyleConstants.CASE_RAISED_PROVINCE);
        assertEquals("Case Raised District", CellStyleConstants.CASE_RAISED_DISTRICT);
        assertEquals("GPS/Registration Province", CellStyleConstants.GPS_REGISTRATION_PROVINCE);
        assertEquals("GPS/Registration District", CellStyleConstants.GPS_REGISTRATION_DISTRICT);
        assertEquals("Onboarding Date", CellStyleConstants.ONBOARDING_DATE);
        assertEquals("Case Status", CellStyleConstants.CASE_STATUS);
        assertEquals("Case Comments", CellStyleConstants.CASE_COMMENTS);
        assertEquals("Facility Name", CellStyleConstants.FACILITY_NAME);
        assertEquals("Validated By", CellStyleConstants.VALIDATED_BY);
        assertEquals("Resolved By", CellStyleConstants.RESOLVED_BY);
        assertEquals("Resolved", CellStyleConstants.RESOLVED);
        assertEquals("Validated", CellStyleConstants.VALIDATED);
        assertEquals("Type of Patient", CellStyleConstants.TYPE_OF_PATIENT);
    }
}
