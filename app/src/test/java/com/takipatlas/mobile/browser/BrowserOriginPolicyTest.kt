package com.takipatlas.mobile.browser

import org.junit.Assert.*
import org.junit.Test

class BrowserOriginPolicyTest {
    @Test fun onlyHttpsInstagramOrFacebookAllowed() {
        assertTrue(BrowserOriginPolicy.isTrustedWebUrl("https://www.instagram.com/accounts/login/"))
        assertTrue(BrowserOriginPolicy.isTrustedWebUrl("https://accountscenter.instagram.com/"))
        assertTrue(BrowserOriginPolicy.isTrustedWebUrl("https://www.facebook.com/login/"))
        assertFalse(BrowserOriginPolicy.isTrustedWebUrl("http://www.instagram.com"))
        assertFalse(BrowserOriginPolicy.isTrustedWebUrl("https://instagram.com.evil.example"))
        assertFalse(BrowserOriginPolicy.isTrustedWebUrl("https://evil-instagram.com"))
        assertFalse(BrowserOriginPolicy.isTrustedWebUrl("javascript:alert(1)"))
        assertFalse(BrowserOriginPolicy.isTrustedWebUrl("https://www.instagram.com:9999/"))
    }

    @Test fun hostDisplayHasNoPathOrQueryTokens() {
        assertEquals("www.instagram.com", BrowserOriginPolicy.displayHost("https://www.instagram.com/?secret=foo"))
    }
}
