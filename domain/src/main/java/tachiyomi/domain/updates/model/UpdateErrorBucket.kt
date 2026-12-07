package tachiyomi.domain.updates.model

/**
 * Richer actionable bucket for update failures, derived from [UpdateErrorCategory]
 * at the update-result boundary.
 *
 * Legacy [update_errors.category] ordinals are preserved unchanged; this bucket is
 * stored separately in the nullable [update_errors.error_bucket] column.
 */
enum class UpdateErrorBucket {
    NONE,
    CLOUDFLARE_VERIFICATION_REQUIRED,
    CLOUDFLARE_VERIFICATION_FAILED,
    HTTP_CLIENT_ERROR,
    HTTP_SERVER_ERROR,
    RATE_LIMITED,
    NETWORK_ERROR,
    PARSE_ERROR,
    EMPTY_RESULT,
    SOURCE_UNAVAILABLE,
    UNKNOWN
}

/**
 * Derives a display bucket from a legacy [UpdateErrorCategory] ordinal for rows where
 * [update_errors.error_bucket] is NULL. Never rewrites legacy stored data.
 */
fun UpdateErrorCategory.toLegacyBucket(): UpdateErrorBucket = when (this) {
    UpdateErrorCategory.CLOUDFLARE -> UpdateErrorBucket.CLOUDFLARE_VERIFICATION_REQUIRED
    UpdateErrorCategory.SOURCE_UNAVAILABLE -> UpdateErrorBucket.SOURCE_UNAVAILABLE
    UpdateErrorCategory.SOURCE_ERROR -> UpdateErrorBucket.UNKNOWN
    UpdateErrorCategory.NETWORK -> UpdateErrorBucket.NETWORK_ERROR
    UpdateErrorCategory.RATE_LIMIT -> UpdateErrorBucket.RATE_LIMITED
    UpdateErrorCategory.APP_STORAGE -> UpdateErrorBucket.UNKNOWN
    UpdateErrorCategory.OTHER -> UpdateErrorBucket.UNKNOWN
}

/**
 * Maps a bucket back to a legacy [UpdateErrorCategory] for storage in the existing
 * [update_errors.category] column. The ordinal contract of that column is preserved.
 */
fun UpdateErrorBucket.toLegacyCategory(): UpdateErrorCategory = when (this) {
    UpdateErrorBucket.NONE -> UpdateErrorCategory.OTHER
    UpdateErrorBucket.CLOUDFLARE_VERIFICATION_REQUIRED -> UpdateErrorCategory.CLOUDFLARE
    UpdateErrorBucket.CLOUDFLARE_VERIFICATION_FAILED -> UpdateErrorCategory.CLOUDFLARE
    UpdateErrorBucket.HTTP_CLIENT_ERROR -> UpdateErrorCategory.SOURCE_ERROR
    UpdateErrorBucket.HTTP_SERVER_ERROR -> UpdateErrorCategory.SOURCE_ERROR
    UpdateErrorBucket.RATE_LIMITED -> UpdateErrorCategory.RATE_LIMIT
    UpdateErrorBucket.NETWORK_ERROR -> UpdateErrorCategory.NETWORK
    UpdateErrorBucket.PARSE_ERROR -> UpdateErrorCategory.SOURCE_ERROR
    UpdateErrorBucket.EMPTY_RESULT -> UpdateErrorCategory.OTHER
    UpdateErrorBucket.SOURCE_UNAVAILABLE -> UpdateErrorCategory.SOURCE_UNAVAILABLE
    UpdateErrorBucket.UNKNOWN -> UpdateErrorCategory.OTHER
}
