package eu.kanade.tachiyomi.network

import android.content.Context
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantLock

class VerificationGate(
    private val context: Context,
    private val scope: CoroutineScope,
    private val cookieManager: AndroidCookieJar,
) {

    private val hostStates = ConcurrentHashMap<String, HostState>()

    private val COOLDOWN_DURATION = Duration.ofMinutes(10)

    enum class HostStatus {
        IDLE,
        CHALLENGED,
        VERIFYING,
        VERIFIED,
        COOLDOWN,
        FAILED
    }

    data class PendingRequest(
        val deferred: CompletableDeferred<VerificationResult>,
        val host: String,
    )

    class HostState(
        var status: HostStatus = HostStatus.IDLE,
        var verificationDeferred: CompletableDeferred<VerificationResult>? = null,
        var cooldownUntil: Instant? = null,
        var challengeUrl: String? = null,
        var originalRequest: Request? = null,
        var challengeResponse: Response? = null,
        val pendingRequests: MutableList<PendingRequest> = mutableListOf(),
    ) {
        val lock = ReentrantLock()
    }

    sealed class VerificationResult {
        data class Success(val clearance: String) : VerificationResult()
        data class Failed(val reason: String) : VerificationResult()
        object Dismissed : VerificationResult()
        object Timeout : VerificationResult()
        object NotActive : VerificationResult()
    }

    fun getHostState(host: String): HostState {
        return hostStates.computeIfAbsent(host) { HostState() }
    }

    fun isBlockedForBackgroundWork(host: String): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            return state.status in setOf(
                HostStatus.CHALLENGED,
                HostStatus.VERIFYING,
                HostStatus.COOLDOWN,
                HostStatus.FAILED
            )
        } finally {
            state.lock.unlock()
        }
    }

    fun isHostChallenged(host: String): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            return state.status in setOf(HostStatus.CHALLENGED, HostStatus.VERIFYING)
        } finally {
            state.lock.unlock()
        }
    }

    fun isHostChallengedOrVerifying(host: String): Boolean {
        return isHostChallenged(host)
    }

    fun isHostInCooldown(host: String): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            return state.status == HostStatus.COOLDOWN &&
                (state.cooldownUntil == null || state.cooldownUntil!! > Instant.now())
        } finally {
            state.lock.unlock()
        }
    }

    fun isHostVerified(host: String): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            return state.status == HostStatus.VERIFIED
        } finally {
            state.lock.unlock()
        }
    }

    fun isAnyHostChallengedOrVerifying(): Boolean {
        return hostStates.values.any { state ->
            state.lock.lock()
            try {
                state.status in setOf(HostStatus.CHALLENGED, HostStatus.VERIFYING)
            } finally {
                state.lock.unlock()
            }
        }
    }

    /**
     * Returns the result of an already-active verification for [host], suspending until it
     * completes. Returns [VerificationResult.NotActive] immediately if no verification is active.
     * Never starts verification, never opens a popup, never creates a network request.
     */
    suspend fun awaitActiveVerification(host: String): VerificationResult {
        val state = getHostState(host)
        val deferred: CompletableDeferred<VerificationResult>?
        val active: Boolean
        state.lock.lock()
        try {
            deferred = state.verificationDeferred
            active = state.status in setOf(HostStatus.CHALLENGED, HostStatus.VERIFYING)
        } finally {
            state.lock.unlock()
        }
        return if (deferred != null && active) deferred.await() else VerificationResult.NotActive
    }

    fun startVerification(
        host: String,
        challengeUrl: String,
        originalRequest: Request,
        challengeResponse: Response,
    ): CompletableDeferred<VerificationResult> {
        val state = getHostState(host)
        state.lock.lock()
        try {
            val deferred = CompletableDeferred<VerificationResult>()
            state.status = HostStatus.VERIFYING
            state.verificationDeferred = deferred
            state.challengeUrl = challengeUrl
            state.originalRequest = originalRequest
            state.challengeResponse = challengeResponse
            return deferred
        } finally {
            state.lock.unlock()
        }
    }

    fun registerPendingRequest(
        host: String,
        deferred: CompletableDeferred<VerificationResult>,
    ): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            return when (state.status) {
                HostStatus.VERIFYING, HostStatus.CHALLENGED -> {
                    state.pendingRequests.add(PendingRequest(deferred, host))
                    true
                }
                else -> false
            }
        } finally {
            state.lock.unlock()
        }
    }

    fun completeVerification(host: String, result: VerificationResult) {
        val state = getHostState(host)
        state.lock.lock()
        try {
            state.verificationDeferred?.complete(result)
            state.verificationDeferred = null

            when (result) {
                is VerificationResult.Success -> {
                    state.status = HostStatus.VERIFIED
                    state.cooldownUntil = null
                }
                is VerificationResult.Failed, is VerificationResult.Dismissed, is VerificationResult.Timeout -> {
                    state.status = HostStatus.COOLDOWN
                    state.cooldownUntil = Instant.now().plus(COOLDOWN_DURATION)
                }
                is VerificationResult.NotActive -> {
                    // No-op: not an active verification result
                }
            }

            val pending = state.pendingRequests.toList()
            state.pendingRequests.clear()
            for (req in pending) {
                req.deferred.complete(result)
            }
        } finally {
            state.lock.unlock()
        }
    }

    fun revalidateCookie(host: String): Boolean {
        val state = getHostState(host)
        state.lock.lock()
        try {
            if (state.status == HostStatus.VERIFIED) {
                val clearance = cookieManager.getCookieValue(
                    "https://$host/".toHttpUrlOrNull()!!,
                    "cf_clearance",
                )
                if (clearance.isNullOrBlank()) {
                    state.status = HostStatus.IDLE
                    return false
                }
                return true
            }
            return false
        } finally {
            state.lock.unlock()
        }
    }

    fun resetHost(host: String) {
        hostStates.remove(host)
    }
}

class VerificationRequiredException(
    val host: String,
    val reason: String,
) : IOException("$host: $reason")