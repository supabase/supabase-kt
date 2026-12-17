package io.supabase.annotations

/**
 * Used to mark DSL functions
 */
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
@DslMarker
annotation class SupabaseDsl
