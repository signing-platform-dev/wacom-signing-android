package com.steven.dynamicformdemo.wacom

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color
import android.graphics.Point
import android.util.Base64
import android.util.DisplayMetrics
import androidx.activity.result.ActivityResult
import com.steven.dynamicformdemo.BuildConfig
import com.wacom.signature.sdk.Hash
import com.wacom.signature.sdk.Key
import com.wacom.signature.sdk.SignatureFormat
import com.wacom.signature.sdk.activity.DynamicCaptureActivity
import java.security.MessageDigest
import org.json.JSONObject

object WacomSignatureCapture {

    private const val CAPTURE_WINDOW_MARGIN_PERCENT = 0.05f
    private const val MAX_PORTRAIT_WIDTH_INCH = 3.0f
    private const val MAX_PORTRAIT_HEIGHT_INCH = 3.0f
    private const val MAX_LANDSCAPE_WIDTH_INCH = 3.5f
    private const val MAX_LANDSCAPE_HEIGHT_INCH = 2.5f

    /*
        Old format:
        WACOM_SIGNATURE_BASE64:<fssBase64>

        New format:
        WACOM_SIGNATURE_JSON:{
            "version":1,
            "evidenceFormat":"WACOM_FSS",
            "evidenceBase64":"...",
            "imageMimeType":"image/png",
            "imageBase64":"..."
        }

        We keep the old prefix for backward compatibility.
    */
    const val SIGNATURE_PREFIX = "WACOM_SIGNATURE_BASE64:"
    const val SIGNATURE_JSON_PREFIX = "WACOM_SIGNATURE_JSON:"

    private const val SIGNATURE_VERSION = 1
    private const val EVIDENCE_FORMAT = "WACOM_FSS"
    private const val IMAGE_MIME_TYPE = "image/png"

    data class CaptureResult(
        val signatureAnswer: String?,
        val errorMessage: String?
    )

    data class SignaturePayload(
        val version: Int,
        val evidenceFormat: String,
        val evidenceBase64: String,
        val imageMimeType: String?,
        val imageBase64: String?
    )

    fun isConfigured(): Boolean {
        return BuildConfig.WACOM_SIGNATURE_LICENSE.isNotBlank()
    }

    fun findActivity(context: Context): Activity? {
        var currentContext = context

        while (currentContext is ContextWrapper) {
            if (currentContext is Activity) {
                return currentContext
            }

            currentContext = currentContext.baseContext
        }

        return null
    }

    fun createCaptureIntent(
        activity: Activity,
        who: String,
        why: String
    ): Intent {
        if (!isConfigured()) {
            throw IllegalStateException("Wacom license is missing.")
        }

        val dimensions = getCaptureWindowDimensions(activity)

        val intent = Intent(activity, DynamicCaptureActivity::class.java)

        intent.putExtra(DynamicCaptureActivity.LICENSE, BuildConfig.WACOM_SIGNATURE_LICENSE)
        intent.putExtra(DynamicCaptureActivity.WHO, who)
        intent.putExtra(DynamicCaptureActivity.WHY, why)
        intent.putExtra(DynamicCaptureActivity.WIDTH, dimensions.x)
        intent.putExtra(DynamicCaptureActivity.HEIGHT, dimensions.y)
        intent.putExtra(DynamicCaptureActivity.INK_COLOR, Color.BLACK)
        intent.putExtra(DynamicCaptureActivity.INK_WIDTH, 2.5f)
        intent.putExtra(DynamicCaptureActivity.KEY, Key(Key.Type.KeySHA512))
        intent.putExtra(DynamicCaptureActivity.TOUCH_ENABLE, true)

        /*
            Keep FSS as the secure Wacom evidence format.
            We render a PNG copy after capture for visible PDF appearance.
        */
        intent.putExtra(DynamicCaptureActivity.SIGNATURE_FORMAT, SignatureFormat.FSS)

        val signedText = "$who|$why"
        val messageDigest = MessageDigest.getInstance("SHA-512")

        val hash = Hash(Hash.HashType.KeySHA512)
        hash.setHash(messageDigest.digest(signedText.toByteArray()))

        intent.putExtra(DynamicCaptureActivity.HASH, hash)

        return intent
    }

    fun readCaptureResult(result: ActivityResult): CaptureResult {
        val data = result.data

        if (data == null) {
            return CaptureResult(
                signatureAnswer = null,
                errorMessage = "Signature capture was cancelled."
            )
        }

        val exception = data.getSerializableExtra(
            DynamicCaptureActivity.CAPTURE_EXCEPTION
        ) as? Exception

        if (exception != null) {
            return CaptureResult(
                signatureAnswer = null,
                errorMessage = exception.message ?: "Signature capture failed."
            )
        }

        if (result.resultCode != Activity.RESULT_OK) {
            return CaptureResult(
                signatureAnswer = null,
                errorMessage = "Signature capture was cancelled."
            )
        }

        if (!data.hasExtra(DynamicCaptureActivity.SIGNATURE_DATA)) {
            return CaptureResult(
                signatureAnswer = null,
                errorMessage = "No signature data was returned."
            )
        }

        val signatureString = data.getStringExtra(DynamicCaptureActivity.SIGNATURE_DATA)
        val signatureBytes = data.getByteArrayExtra(DynamicCaptureActivity.SIGNATURE_DATA)

        val evidenceBytes = when {
            signatureBytes != null -> signatureBytes
            signatureString != null -> signatureString.toByteArray()
            else -> null
        }

        if (evidenceBytes == null) {
            return CaptureResult(
                signatureAnswer = null,
                errorMessage = "Signature data was empty."
            )
        }

        val evidenceBase64 = Base64.encodeToString(
            evidenceBytes,
            Base64.NO_WRAP
        )

        /*
            This tries to render the Wacom FSS data into a visible PNG image.

            If rendering fails because the SDK class/method is unavailable,
            we still return the secure evidence data, so signature capture does not break.
        */
        val imageBase64 = renderSignaturePngBase64(
            signatureBytes = signatureBytes,
            signatureString = signatureString
        )

        val answer = buildSignatureAnswer(
            evidenceBase64 = evidenceBase64,
            imageBase64 = imageBase64
        )

        return CaptureResult(
            signatureAnswer = answer,
            errorMessage = null
        )
    }

    fun parseSignatureAnswer(answer: String): SignaturePayload? {
        return try {
            when {
                answer.startsWith(SIGNATURE_JSON_PREFIX) -> {
                    val jsonText = answer.removePrefix(SIGNATURE_JSON_PREFIX)
                    val json = JSONObject(jsonText)

                    SignaturePayload(
                        version = json.optInt("version", SIGNATURE_VERSION),
                        evidenceFormat = json.optString("evidenceFormat", EVIDENCE_FORMAT),
                        evidenceBase64 = json.optString("evidenceBase64"),
                        imageMimeType = json.optString("imageMimeType", IMAGE_MIME_TYPE),
                        imageBase64 = json.optString("imageBase64").ifBlank {
                            null
                        }
                    )
                }

                answer.startsWith(SIGNATURE_PREFIX) -> {
                    SignaturePayload(
                        version = 0,
                        evidenceFormat = EVIDENCE_FORMAT,
                        evidenceBase64 = answer.removePrefix(SIGNATURE_PREFIX),
                        imageMimeType = null,
                        imageBase64 = null
                    )
                }

                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun hasVisibleSignatureImage(answer: String): Boolean {
        return !extractVisibleSignaturePngBase64(answer).isNullOrBlank()
    }

    fun extractVisibleSignaturePngBase64(answer: String): String? {
        return parseSignatureAnswer(answer)?.imageBase64
    }

    fun extractEvidenceBase64(answer: String): String? {
        return parseSignatureAnswer(answer)?.evidenceBase64
    }

    fun getSignatureDisplayText(answer: String): String {
        val payload = parseSignatureAnswer(answer)

        if (payload == null) {
            return "Signature captured"
        }

        return if (!payload.imageBase64.isNullOrBlank()) {
            "Wacom signature captured with visible image"
        } else {
            "Wacom signature captured securely"
        }
    }

    private fun buildSignatureAnswer(
        evidenceBase64: String,
        imageBase64: String?
    ): String {
        val json = JSONObject()
            .put("version", SIGNATURE_VERSION)
            .put("evidenceFormat", EVIDENCE_FORMAT)
            .put("evidenceBase64", evidenceBase64)

        if (!imageBase64.isNullOrBlank()) {
            json.put("imageMimeType", IMAGE_MIME_TYPE)
            json.put("imageBase64", imageBase64)
        }

        return SIGNATURE_JSON_PREFIX + json.toString()
    }

    private fun renderSignaturePngBase64(
        signatureBytes: ByteArray?,
        signatureString: String?
    ): String? {
        var sigObjClass: Class<*>? = null
        var sigObj: Any? = null

        return try {
            sigObjClass = Class.forName("com.florentis.signature.SigObj")
            sigObj = sigObjClass.getDeclaredConstructor().newInstance()

            val loaded = loadSignatureIntoSigObj(
                sigObjClass = sigObjClass,
                sigObj = sigObj,
                signatureBytes = signatureBytes,
                signatureString = signatureString
            )

            if (!loaded) {
                return null
            }

            val outputBase64Flag = getSigObjFlag(
                sigObjClass = sigObjClass,
                flagName = "outputBase64"
            )

            val color32Flag = getSigObjFlag(
                sigObjClass = sigObjClass,
                flagName = "color32BPP"
            )

            val transparentFlag = getSigObjFlag(
                sigObjClass = sigObjClass,
                flagName = "backgroundTransparent"
            )

            if (outputBase64Flag == null) {
                return null
            }

            val flags = outputBase64Flag or
                    (color32Flag ?: 0) or
                    (transparentFlag ?: 0)

            val renderBitmapMethod = sigObjClass.getMethod(
                "renderBitmap",
                String::class.java,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                String::class.java,
                Float::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Float::class.javaPrimitiveType,
                Float::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            )

            val result = renderBitmapMethod.invoke(
                sigObj,
                null,
                700,
                240,
                IMAGE_MIME_TYPE,
                0.7f,
                0x000000,
                0xFFFFFF,
                6.0f,
                6.0f,
                flags
            )

            when (result) {
                is String -> result
                is ByteArray -> Base64.encodeToString(result, Base64.NO_WRAP)
                else -> null
            }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching {
                sigObjClass
                    ?.getMethod("close")
                    ?.invoke(sigObj)
            }
        }
    }

    private fun loadSignatureIntoSigObj(
        sigObjClass: Class<*>,
        sigObj: Any,
        signatureBytes: ByteArray?,
        signatureString: String?
    ): Boolean {
        if (signatureBytes != null) {
            val loadedBytes = tryInvokeMethod(
                targetClass = sigObjClass,
                target = sigObj,
                methodName = "sigData",
                parameterTypes = arrayOf(ByteArray::class.java),
                args = arrayOf(signatureBytes)
            ) || tryInvokeMethod(
                targetClass = sigObjClass,
                target = sigObj,
                methodName = "setSigData",
                parameterTypes = arrayOf(ByteArray::class.java),
                args = arrayOf(signatureBytes)
            )

            if (loadedBytes) {
                return true
            }
        }

        if (!signatureString.isNullOrBlank()) {
            val loadedText = tryInvokeMethod(
                targetClass = sigObjClass,
                target = sigObj,
                methodName = "sigText",
                parameterTypes = arrayOf(String::class.java),
                args = arrayOf(signatureString)
            ) || tryInvokeMethod(
                targetClass = sigObjClass,
                target = sigObj,
                methodName = "setSigText",
                parameterTypes = arrayOf(String::class.java),
                args = arrayOf(signatureString)
            )

            if (loadedText) {
                return true
            }
        }

        return false
    }

    private fun tryInvokeMethod(
        targetClass: Class<*>,
        target: Any,
        methodName: String,
        parameterTypes: Array<Class<*>>,
        args: Array<Any?>
    ): Boolean {
        return try {
            val method = targetClass.getMethod(
                methodName,
                *parameterTypes
            )

            method.invoke(
                target,
                *args
            )

            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun getSigObjFlag(
        sigObjClass: Class<*>,
        flagName: String
    ): Int? {
        return try {
            sigObjClass.getField(flagName).getInt(null)
        } catch (_: Throwable) {
            try {
                val field = sigObjClass.getDeclaredField(flagName)
                field.isAccessible = true
                field.getInt(null)
            } catch (_: Throwable) {
                null
            }
        }
    }

    private fun getCaptureWindowDimensions(activity: Activity): Point {
        val display = activity.windowManager.defaultDisplay
        val size = Point()
        display.getSize(size)

        val displayMetrics = DisplayMetrics()
        display.getMetrics(displayMetrics)

        val screenWidthInch = size.x / displayMetrics.xdpi
        val screenHeightInch = size.y / displayMetrics.ydpi

        val marginX = CAPTURE_WINDOW_MARGIN_PERCENT * screenWidthInch
        val marginY = CAPTURE_WINDOW_MARGIN_PERCENT * screenHeightInch

        var windowWidthInch = screenWidthInch - (marginX * 2)
        var windowHeightInch = screenHeightInch - (marginY * 2)

        if (screenWidthInch < screenHeightInch) {
            if (windowWidthInch > MAX_PORTRAIT_WIDTH_INCH) {
                windowWidthInch = MAX_PORTRAIT_WIDTH_INCH
            }

            if (windowHeightInch > MAX_PORTRAIT_HEIGHT_INCH) {
                windowHeightInch = MAX_PORTRAIT_HEIGHT_INCH
            }
        } else {
            if (windowWidthInch > MAX_LANDSCAPE_WIDTH_INCH) {
                windowWidthInch = MAX_LANDSCAPE_WIDTH_INCH
            }

            if (windowHeightInch > MAX_LANDSCAPE_HEIGHT_INCH) {
                windowHeightInch = MAX_LANDSCAPE_HEIGHT_INCH
            }
        }

        val windowWidthPixels = (windowWidthInch * displayMetrics.xdpi).toInt()
        val windowHeightPixels = (windowHeightInch * displayMetrics.ydpi).toInt()

        return Point(windowWidthPixels, windowHeightPixels)
    }
}