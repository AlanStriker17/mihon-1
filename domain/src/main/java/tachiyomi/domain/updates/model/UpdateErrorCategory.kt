package tachiyomi.domain.updates.model

import dev.icerock.moko.resources.StringResource
import tachiyomi.i18n.MR

enum class UpdateErrorCategory(val titleRes: StringResource) {
    CLOUDFLARE(MR.strings.update_error_category_cloudflare),
    SOURCE_UNAVAILABLE(MR.strings.update_error_category_source_unavailable),
    SOURCE_ERROR(MR.strings.update_error_category_source_error),
    NETWORK(MR.strings.update_error_category_network),
    RATE_LIMIT(MR.strings.update_error_category_rate_limit),
    APP_STORAGE(MR.strings.update_error_category_app_storage),
    OTHER(MR.strings.update_error_category_other),
}
