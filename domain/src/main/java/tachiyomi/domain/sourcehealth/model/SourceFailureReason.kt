package tachiyomi.domain.sourcehealth.model

enum class SourceFailureReason(val code: String) {
    NETWORK_UNAVAILABLE("NETWORK_UNAVAILABLE"),
    SERVER_ERROR("SERVER_ERROR"),
    BLOCKED_OR_VERIFICATION_REQUIRED("BLOCKED_OR_VERIFICATION_REQUIRED"),
    UNKNOWN("UNKNOWN"),
    ;

    companion object {
        fun fromCode(code: String): SourceFailureReason? {
            return entries.firstOrNull { it.code == code }
        }
    }
}