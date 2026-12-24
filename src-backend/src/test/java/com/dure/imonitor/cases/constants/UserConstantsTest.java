package com.dure.imonitor.cases.constants;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

class UserConstantsTest {

    @Test
    void testAllConstants() {
        assertEquals("userId", UserConstants.USER_ID);
        assertEquals("userRegLocationDetails", UserConstants.USER_REG_LOCATION_DETAILS);
        assertEquals("userRegLocationDetailsId.district", UserConstants.USER_REG_LOCATION_DETAILS_DISTRICT);
        assertEquals("Registration", UserConstants.REGISTRATION);
    }
}
