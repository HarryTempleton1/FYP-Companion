package com.example.fypcompanion.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UrlHelperTest {

    @Test fun addsHttpsWhenSchemeMissing() = assertEquals("https://example.com", UrlHelper.normalise("example.com"))

    @Test fun keepsHttpsLink() = assertEquals("https://a.com/x", UrlHelper.normalise("https://a.com/x"))

    @Test fun keepsHttpLink() = assertEquals("http://a.com", UrlHelper.normalise("http://a.com"))

    @Test fun trimsSurroundingWhitespace() = assertEquals("https://a.com", UrlHelper.normalise("  https://a.com  "))

    @Test fun blankInputIsRejected() = assertNull(UrlHelper.normalise("   "))

    @Test fun inputWithSpacesIsRejected() = assertNull(UrlHelper.normalise("not a link"))
}
