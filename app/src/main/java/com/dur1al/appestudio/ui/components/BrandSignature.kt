/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.dur1al.appestudio.R

/**
 * Firma de autoría: logo d1 y "Hecho por <autor>", enlazada al sitio del autor.
 *
 * El autor y la URL salen de `brand.author` y `brand.websiteUrl` en gradle.properties, así que
 * un fork cambia la firma sin tocar código. Ver TRADEMARKS.md antes de redistribuir.
 */
@Composable
fun BrandSignature(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val author = stringResource(R.string.brand_author)
    val linkDescription = stringResource(R.string.brand_signature_link, author)
    TextButton(
        onClick = { context.openUrl(context.getString(R.string.brand_website_url)) },
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = linkDescription },
    ) {
        // Decorativo: el texto y la descripción del enlace ya nombran al autor
        Image(painterResource(R.drawable.ic_brand_d1), contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.brand_signature, author),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
        )
    }
}

/** Abre [url] en el navegador. Si no hay ninguno instalado, no hace nada. */
fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        // Sin navegador: la app sigue funcionando
    }
}
