/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.content

/**
 * Comprueba que [url] sea una dirección web válida (`http://` o `https://`) sin espacios ni
 * caracteres de control antes de aceptarla en un paquete o abrirla con un Intent.
 */
fun isAllowedWebUrl(url: String): Boolean {
    if (url.isBlank()) return false
    if (url.any { it.isWhitespace() || it.isISOControl() }) return false
    val separatorIndex = url.indexOf("://")
    if (separatorIndex <= 0) return false
    val scheme = url.substring(0, separatorIndex).lowercase()
    if (scheme != "http" && scheme != "https") return false
    val rest = url.substring(separatorIndex + 3)
    if (rest.isEmpty()) return false
    val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#')
    if (authority.isBlank()) return false
    val userlessAuthority = authority.substringAfterLast('@')
    if (userlessAuthority.isBlank()) return false
    if (userlessAuthority.startsWith('[')) {
        return userlessAuthority.indexOf(']') > 1
    }
    val host = userlessAuthority.substringBefore(':')
    return host.isNotBlank()
}
