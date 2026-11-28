/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.content.isAllowedWebUrl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlSafetyTest {

    @Test
    fun `acepta urls http y https validas`() {
        assertTrue(isAllowedWebUrl("https://dur1al.cl"))
        assertTrue(isAllowedWebUrl("http://ejemplo.org/ruta?a=1#seccion"))
        assertTrue(isAllowedWebUrl("HTTPS://kotlinlang.org/docs/home.html"))
        assertTrue(isAllowedWebUrl("https://[::1]:8080/recurso"))
    }

    @Test
    fun `rechaza esquemas no web y formatos invalidos`() {
        assertFalse(isAllowedWebUrl(""))
        assertFalse(isAllowedWebUrl("   "))
        assertFalse(isAllowedWebUrl("javascript:alert(1)"))
        assertFalse(isAllowedWebUrl("file:///etc/passwd"))
        assertFalse(isAllowedWebUrl("content://com.ejemplo/archivo"))
        assertFalse(isAllowedWebUrl("intent://scan/#Intent;scheme=zxing;end"))
        assertFalse(isAllowedWebUrl("ftp://ejemplo.org"))
        assertFalse(isAllowedWebUrl("https://"))
        assertFalse(isAllowedWebUrl("https:///sin-host"))
        assertFalse(isAllowedWebUrl("https://ejemplo.org/con espacio"))
        assertFalse(isAllowedWebUrl("https://ejemplo.org/\n"))
        assertFalse(isAllowedWebUrl("https://:8080"))
        assertFalse(isAllowedWebUrl("https://usuario@"))
    }
}
