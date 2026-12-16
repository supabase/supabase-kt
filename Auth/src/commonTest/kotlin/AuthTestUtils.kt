import io.supabase.auth.Auth
import io.supabase.auth.status.SessionStatus

fun Auth.sessionFlag() = (sessionStatus.value as SessionStatus.Authenticated).flag