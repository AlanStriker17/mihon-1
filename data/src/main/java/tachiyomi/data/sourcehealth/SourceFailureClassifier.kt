package tachiyomi.data.sourcehealth

import tachiyomi.domain.sourcehealth.model.SourceFailureReason
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.PortUnreachableException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException
import javax.net.ssl.SSLException

object SourceFailureClassifier {

    fun classify(
        throwable: Throwable,
        statusCode: Int? = null,
    ): SourceFailureReason {
        return when {
            throwable.isNetworkFailure() -> SourceFailureReason.NETWORK_UNAVAILABLE
            statusCode != null && statusCode in 500..599 -> SourceFailureReason.SERVER_ERROR
            statusCode == 403 || statusCode == 429 -> SourceFailureReason.BLOCKED_OR_VERIFICATION_REQUIRED
            else -> SourceFailureReason.UNKNOWN
        }
    }

    private fun Throwable.isNetworkFailure(): Boolean {
        return when (this) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException,
            is SSLException,
            is NoRouteToHostException,
            is PortUnreachableException,
            is UnknownServiceException,
            -> true
            else -> false
        }
    }
}