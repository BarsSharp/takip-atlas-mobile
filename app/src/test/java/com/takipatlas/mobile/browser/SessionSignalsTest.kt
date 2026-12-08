package com.takipatlas.mobile.browser

import org.junit.Assert.*
import org.junit.Test

class SessionSignalsTest {
    @Test fun noCookieMeansLoginRequired() {
        assertEquals(SessionStatus.LOGIN_REQUIRED, SessionSignals.classify("https://www.instagram.com/", null))
    }

    @Test fun csrfCookieIsNotAnAuthenticatedSession() {
        assertEquals(
            SessionStatus.LOGIN_REQUIRED,
            SessionSignals.classify("https://www.instagram.com/", "csrftoken=abc; mid=456")
        )
    }

    @Test fun sessionCookieIsOnlySessionHint() {
        assertEquals(
            SessionStatus.SESSION_DETECTED,
            SessionSignals.classify("https://www.instagram.com/", "csrftoken=abc; sessionid=exampleValue")
        )
    }

    @Test fun loginPageOverridesStaleSessionMarker() {
        assertEquals(
            SessionStatus.LOGIN_REQUIRED,
            SessionSignals.classify("https://www.instagram.com/accounts/login/", "sessionid=old")
        )
    }

    @Test fun verificationAlwaysRequiresUser() {
        assertEquals(
            SessionStatus.VERIFICATION_REQUIRED,
            SessionSignals.classify("https://www.instagram.com/challenge/", "sessionid=ok")
        )
        assertEquals(
            SessionStatus.VERIFICATION_REQUIRED,
            SessionSignals.classify("https://www.instagram.com/accounts/two_factor/", null)
        )
    }

    @Test fun cookieValuesNeverReachState() {
        val s = BrowserUiState()
        assertFalse(s.toString().contains("sessionid"))
    }
}
