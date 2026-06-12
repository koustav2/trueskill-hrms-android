package com.trueskill.hrms.core.network

import android.net.Uri
import com.trueskill.hrms.BuildConfig

/**
 * Scheme://host[:port] of the API server, used to turn relative upload paths
 * (e.g. "/uploads/abc.jpg") into absolute image URLs.
 *
 * IMPORTANT: do NOT derive this with BASE_URL.substringBefore("/api") — when the
 * API host itself starts with "api" (e.g. api.truehr.co.in) that matches the
 * "//api" in the scheme and collapses the origin to "https:/", breaking every
 * image. Parse the URL instead.
 */
val SERVER_ORIGIN: String by lazy {
    val u = Uri.parse(BuildConfig.BASE_URL)
    val port = if (u.port != -1) ":${u.port}" else ""
    "${u.scheme}://${u.host}$port"
}
