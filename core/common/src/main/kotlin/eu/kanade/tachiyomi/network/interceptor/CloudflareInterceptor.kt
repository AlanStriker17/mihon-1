package eu.kanade.tachiyomi.network.interceptor

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.R.style.Theme_AppCompat_Light_Dialog_Alert
import androidx.core.content.ContextCompat
import androidx.webkit.ScriptHandler
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import eu.kanade.tachiyomi.network.AndroidCookieJar
import eu.kanade.tachiyomi.network.VerificationGate
import eu.kanade.tachiyomi.network.VerificationRequiredException
import eu.kanade.tachiyomi.util.system.toWebViewHeaders
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import logcat.LogPriority
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import tachiyomi.core.common.util.system.logcat
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

class CloudflareInterceptor(
    private val context: Context,
    private val cookieManager: AndroidCookieJar,
    private val interceptorScope: CoroutineScope,
    defaultUserAgentProvider: () -> String,
    private val verificationGate: VerificationGate,
) : WebViewInterceptor(context, interceptorScope, defaultUserAgentProvider) {

    private val executor = ContextCompat.getMainExecutor(context)

    private val hostLocks = ConcurrentHashMap<String, ReentrantReadWriteLock>()

    private val listenerScript = """
        addEventListener("message", ({data}) => {
            if (data?.source === "cloudflare-challenge") {
                mihon?.postMessage(data.event);
            }
        })
    """.trimIndent()

    override fun shouldIntercept(response: Response): Boolean {
        return response.header("cf-mitigated") == "challenge" && response.header("Server") in SERVER_CHECK
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val host = request.url.host
        val lock = hostLocks.computeIfAbsent(host) { ReentrantReadWriteLock() }

        val (response, clearance) = lock.read {
            val response = chain.proceed(request)
            if (!shouldIntercept(response)) return response
            response to clearance(request.url)
        }

        var proceed = false

        lock.write {
            if (isCleared(request.url, clearance)) {
                response.close()
                proceed = true
            } else {
                val gate = verificationGate

                if (gate.isHostChallenged(host)) {
                    val pendingDeferred = CompletableDeferred<VerificationGate.VerificationResult>()
                    if (gate.registerPendingRequest(host, pendingDeferred)) {
                        response.close()
                        val result = runBlocking { pendingDeferred.await() }
                        if (result is VerificationGate.VerificationResult.Success) {
                            proceed = true
                        } else {
                            throw VerificationRequiredException(host, result.toString())
                        }
                    }
                }

                if (!proceed) {
                    if (!prepareWebView()) {
                        response.close()
                        throw VerificationRequiredException(host, "WebView not available")
                    }

                    if (gate.isHostInCooldown(host)) {
                        response.close()
                        throw VerificationRequiredException(host, "Host in cooldown")
                    }

                    val challengeUrl = if (request.method == "GET") {
                        request.url.toString()
                    } else {
                        request.url.newBuilder().encodedPath("/").query(null).fragment(null).build().toString()
                    }

                    val deferred = gate.startVerification(host, challengeUrl, request, response)

                    interceptorScope.launch(Dispatchers.Main) {
                        showVerificationPrompt(host, challengeUrl, deferred)
                    }

                    val verificationResult = runBlocking { deferred.await() }

                    when (verificationResult) {
                        is VerificationGate.VerificationResult.Success -> {
                            gate.completeVerification(host, verificationResult)
                            response.close()
                            proceed = true
                        }
                        else -> {
                            gate.completeVerification(host, verificationResult)
                            response.close()
                            throw VerificationRequiredException(host, verificationResult.toString())
                        }
                    }
                }
            }
        }

        return chain.proceed(request)
    }

    override fun intercept(chain: Interceptor.Chain, request: Request, response: Response): Response {
        return chain.proceed(request)
    }

    private fun clearance(url: HttpUrl): String? {
        return cookieManager.get(url).firstOrNull { it.name == "cf_clearance" }?.value
    }

    private fun isCleared(url: HttpUrl, previousClearance: String?): Boolean {
        val clearance = clearance(url)
        return !clearance.isNullOrBlank() && clearance != previousClearance
    }

    private fun showVerificationPrompt(
        host: String,
        challengeUrl: String,
        deferred: CompletableDeferred<VerificationGate.VerificationResult>,
    ) {
        val activity = findActivity(context)
        activity?.runOnUiThread {
            VerificationPromptDialog(activity, host, challengeUrl, deferred, ::createWebView).show()
        } ?: run {
            deferred.complete(VerificationGate.VerificationResult.Failed("No activity available"))
        }
    }

    private fun findActivity(context: Context): Activity? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    private inner class VerificationPromptDialog(
        private val activity: Activity,
        private val host: String,
        private val challengeUrl: String,
        private val deferred: CompletableDeferred<VerificationGate.VerificationResult>,
        private val createWebView: (Request) -> WebView,
    ) {
        private var webview: WebView? = null
        private var listenerScriptHandler: ScriptHandler? = null
        private val useIsolatedWorld = WebViewFeature.isFeatureSupported(WebViewFeature.JS_INJECTION_IN_FRAME_AND_WORLD)

        fun show() {
            val builder = android.app.AlertDialog.Builder(activity, Theme_AppCompat_Light_Dialog_Alert)
            builder.setTitle("Cloudflare Verification Required")
            builder.setMessage("$host requires verification to continue.")
            builder.setCancelable(false)

            webview = createWebView(okhttp3.Request.Builder().url(challengeUrl).build())
            webview?.layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                600,
            )

            setupWebView()

            builder.setView(webview!!)

            builder.setPositiveButton("Continue") { _, _ ->
                if (!deferred.isCompleted) {
                    deferred.complete(VerificationGate.VerificationResult.Dismissed)
                }
                cleanup()
            }

            builder.setNegativeButton("Cancel") { _, _ ->
                if (!deferred.isCompleted) {
                    deferred.complete(VerificationGate.VerificationResult.Dismissed)
                }
                cleanup()
            }

            val dialog = builder.create()
            dialog.setOnDismissListener {
                if (!deferred.isCompleted) {
                    deferred.complete(VerificationGate.VerificationResult.Dismissed)
                }
                cleanup()
            }
            dialog.show()
        }

        private fun setupWebView() {
            webview?.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    if (url == challengeUrl && !useIsolatedWorld) {
                        view.evaluateJavascript(listenerScript, null)
                    }
                }

                override fun onReceivedHttpError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    errorResponse: WebResourceResponse?,
                ) {
                    if (request?.isForMainFrame == true) {
                        if (errorResponse?.responseHeaders["cf-mitigated"] == "challenge") {
                            // Challenge page found, continue waiting
                        }
                    }
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    logcat(LogPriority.ERROR) {
                        "WebView renderer gone during Cloudflare verification: crashed=${detail.didCrash()}, " +
                            "priority=${detail.rendererPriorityAtExit()}, url=$challengeUrl"
                    }
                    if (!deferred.isCompleted) {
                        deferred.complete(VerificationGate.VerificationResult.Failed("Renderer gone"))
                    }
                    return true
                }
            }

            if (useIsolatedWorld) {
                val world = WebViewCompat.getExecutionWorld(webview!!, "mihon")
                val url = challengeUrl.toHttpUrlOrNull()!!
                val origin = if (url.port == HttpUrl.defaultPort(url.scheme)) "${url.scheme}://${url.host}" else "${url.scheme}://${url.host}:${url.port}"
                val origins = setOf(origin)
                WebViewCompat.addWebMessageListener(webview!!, "mihon", origins, world) { _, message, _, isMainFrame, _ ->
                    if (isMainFrame) message.data?.let { handleChallengeEvent(it) }
                }
                listenerScriptHandler = WebViewCompat.addJavaScriptOnEvent(
                    webview!!,
                    listenerScript,
                    WebViewCompat.INJECTION_EVENT_DOCUMENT_START,
                    origins,
                    world,
                )
            } else {
                webview!!.addJavascriptInterface(
                    object {
                        @Suppress("UNUSED_PARAMETER")
                        @JavascriptInterface
                        fun postMessage(event: String) = handleChallengeEvent(event)
                    },
                    "mihon",
                )
            }

            webview!!.loadUrl(challengeUrl)
        }

        private fun handleChallengeEvent(event: String) {
            when (event) {
                "interactiveBegin" -> {
                    if (!deferred.isCompleted) {
                        deferred.complete(VerificationGate.VerificationResult.Dismissed)
                    }
                }
                "fail" -> {
                    if (!deferred.isCompleted) {
                        deferred.complete(VerificationGate.VerificationResult.Failed("Challenge failed"))
                    }
                }
            }
        }

        private fun cleanup() {
            webview?.run {
                if (useIsolatedWorld) {
                    WebViewCompat.removeWebMessageListener(
                        this,
                        WebViewCompat.getExecutionWorld(this, "mihon"),
                        "mihon",
                    )
                } else {
                    removeJavascriptInterface("mihon")
                }
                listenerScriptHandler?.remove()
                stopLoading()
                destroy()
            }
            webview = null
        }
    }
}

private val SERVER_CHECK = arrayOf("cloudflare-nginx", "cloudflare")
private val COOKIE_NAMES = listOf("cf_clearance")