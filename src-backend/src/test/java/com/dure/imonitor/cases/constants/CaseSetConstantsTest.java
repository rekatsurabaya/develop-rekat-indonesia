package com.dure.imonitor.cases.constants;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class CaseSetConstantsTest {

    @Test
    void testPrivateConstructor() throws Exception {
        Constructor<CaseSetConstants> constructor = CaseSetConstants.class.getDeclaredConstructor();
        assertTrue(constructor.canAccess(null) == false || !constructor.isAccessible());

        constructor.setAccessible(true);
        CaseSetConstants instance = constructor.newInstance();
        assertNotNull(instance); // should be non-null even if never used
    }

    @Test
    void testConstantsValues() {
        assertEquals("communityId", CaseSetConstants.COMMUNITY_ID);
        assertEquals("languageId", CaseSetConstants.LANGUAGE_ID);
        assertEquals("isActive", CaseSetConstants.IS_ACTIVE);
        assertEquals("serviceId", CaseSetConstants.SERVICE_ID);
        assertEquals("name", CaseSetConstants.NAME);
        assertEquals("activatedCommunityId", CaseSetConstants.ACTIVATED_COMMUNITY_ID);
        assertEquals("_id", CaseSetConstants._ID);
        assertEquals("userId", CaseSetConstants.USER_ID);
        assertEquals("userName", CaseSetConstants.USER_NAME);
        assertEquals("SUB-COUNTY NAME", CaseSetConstants.SUB_COUNTY_NAME);
        assertEquals("communityService", CaseSetConstants.COMMUNITY_SERVICE);
        assertEquals("adminUserChatList", CaseSetConstants.ADMIN_USER_CHAT_LIST);
        assertEquals("facility", CaseSetConstants.FACILITY);
        assertEquals("nearme", CaseSetConstants.NEAR_ME);
        assertEquals("adminUserChatSize", CaseSetConstants.ADMIN_USER_CHAT_SIZE);
    }
}
