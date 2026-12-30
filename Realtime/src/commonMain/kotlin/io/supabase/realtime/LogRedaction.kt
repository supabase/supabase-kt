package io.supabase.realtime

private val QUERY_STRING = Regex("""\?[^\s,\]]+""")

/**
 * Removes the query string of every URL in this text, so that it can be logged. The websocket URL has the API key in its query.
 */
internal fun String.withoutQueryStrings(): String = replace(QUERY_STRING, "")
