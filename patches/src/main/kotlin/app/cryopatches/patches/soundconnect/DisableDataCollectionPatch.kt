package app.cryopatches.patches.soundconnect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AD_REQUEST_ERROR_CLASS = "Lcom/sony/songpal/adsdkfunctions/common/AdRequestError;"

private val manifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
    "firebase_messaging_auto_init_enabled" to "false",
)

@Suppress("unused")
val disableDataCollectionPatch = patch(
    name = "Disable data collection",
    description = "Disables Sony usage and personal data logging, Firebase Analytics, Crashlytics and Sessions, " +
            "listening history, ads and announcements, push notification registration, the advertising ID and the privacy consent request.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SOUND_CONNECT_13)

    execute {
        // region Sony loggers and Firebase.

        StartTrackingFingerprint.matchAll(2..2).forEach { it.method.returnEarly() }

        // Always opt out, which also turns off collection that was already enabled.
        listOf(EnableLogFingerprint, EnablePersonalDataLogFingerprint).forEach {
            it.method.addInstructions(0, "const/16 p1, 0x0")
        }

        // endregion

        // region Listening history.

        // Sends the played songs to Sony, and can not show anything without the personal data logger.
        ListeningHistoryCardFingerprint.matchAll(2..2).forEach {
            it.method.removeNextListAdd(it.instructionMatches.first().index)
        }

        // endregion

        // region Ads.

        // Answer every request with "no ads exist" instead of sending it, so screens do not wait for a result.
        val startRequest = CreateAdRequestFingerprint.method.instructions.last {
            it.opcode == Opcode.INVOKE_VIRTUAL
        }.let { (it as ReferenceInstruction).reference as MethodReference }
        val adController = CreateAdRequestFingerprint.originalClassDef.fields.single {
            it.type == startRequest.definingClass
        }

        startRequest.getMutableMethod().apply {
            val callback = instructions.last { it.opcode == Opcode.IGET_OBJECT }
                .let { (it as ReferenceInstruction).reference as FieldReference }
            val onError = classDefBy(callback.type).methods.single {
                it.parameterTypes.singleOrNull()?.toString() == AD_REQUEST_ERROR_CLASS
            }

            addInstructions(
                0,
                """
                    iget-object v0, p0, $callback
                    sget-object p0, $AD_REQUEST_ERROR_CLASS->NOT_EXIST_AD:$AD_REQUEST_ERROR_CLASS
                    invoke-interface { v0, p0 }, $onError
                    return-void
                """
            )
        }

        StartAdRequestFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, $adController
                const/4 v1, 0x0
                invoke-virtual { v0, v1 }, $startRequest
                return-void
            """
        )

        // endregion

        // region Push notifications.

        PushDeviceRegisterFingerprint.matchAll(3..3).forEach { it.method.returnEarly() }

        // endregion

        // region Privacy consent.

        // Without a logger id the request fails, and the welcome screen can not be completed.
        // Continue as if Sony answered that no consent is needed.
        ResolvePrivacyConsentFingerprint.matchAll().map { it.method }.single {
            it.parameterTypes.size == 6
        }.apply {
            val callbackType = parameterTypes[4].toString()
            val invoke = classDefBy(callbackType).methods.single()

            addInstructions(
                0,
                """
                    move-object/from16 v0, p5
                    const-string v1, ""
                    invoke-interface { v0, v1 }, $invoke
                    return-void
                """
            )
        }

        LaunchPrivacyConsentFingerprint.matchAll(2..2).forEach { it.method.returnEarly(false) }

        // Both items no longer do anything.
        AboutThisAppItemsFingerprint.let {
            it.instructionMatches.map { match -> match.index }.sortedDescending().forEach { index ->
                it.method.removeNextListAdd(index)
            }
        }

        // endregion

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission").filter {
                it.attribute("android:name") == "com.google.android.gms.permission.AD_ID"
            }.toList().forEach { it.remove() }

            val application = manifest.elements("application").first()
            manifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }
        }
    }
}
