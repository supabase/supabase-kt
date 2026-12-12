package io.supabase.storage

import io.ktor.http.encodeURLPath
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.put

internal fun JsonObjectBuilder.putImageTransformation(transformation: ImageTransformation) {
    transformation.width?.let { put("width", it) }
    transformation.height?.let { put("height", it) }
    transformation.resize?.let { put("resize", it.name.lowercase()) }
    transformation.quality?.let { put("quality", it) }
    transformation.format?.let { put("format", it) }
}

/**
 * Builds the `{bucketId}/{path}` part of a storage URL.
 *
 * The HTTP engine or the gateway resolves `.` and `..` segments, so a key such as `../../rest/v1/rpc/f`
 * would send the request, with the caller's credentials, to another service. Such segments are rejected here,
 * because the request never reaches the storage service that could reject them.
 *
 * @throws IllegalArgumentException if a `/`-separated segment of [bucketId] or [path] is `.` or `..`
 */
internal fun storagePath(bucketId: String, path: String? = null): String {
    require(!bucketId.hasDotSegment()) { "The bucket id must not contain '.' or '..' segments" }
    require(path == null || !path.hasDotSegment()) { "The object path must not contain '.' or '..' segments" }
    val segments = path?.split("/")
    val bucket = bucketId.encodeURLPath(encodeSlash = true)
    return if (segments != null) {
        "$bucket/${segments.joinToString("/") { it.encodeURLPath() }}"
    } else {
        bucket
    }
}

private fun String.hasDotSegment() = split("/").any { it == "." || it == ".." }
