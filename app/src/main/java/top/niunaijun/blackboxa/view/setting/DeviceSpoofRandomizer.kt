package top.niunaijun.blackboxa.view.setting

import top.niunaijun.blackbox.core.system.user.BUserProfileConfig
import kotlin.random.Random

/**
 * Generates randomized but realistic Android device profiles.
 * All values follow the actual format used by real devices.
 */
object DeviceSpoofRandomizer {

    private data class DeviceTemplate(
        val model: String,
        val brand: String,
        val manufacturer: String,
        val device: String,
        val buildId: String,
        val release: String,
        val sdkInt: Int,
        val hardware: String,
    )

    private val DEVICES = listOf(
        DeviceTemplate("Pixel 6",        "google",   "Google",   "oriole",    "SP1A.210812.015", "12", 31, "gs101"),
        DeviceTemplate("Pixel 6 Pro",    "google",   "Google",   "raven",     "SP1A.210812.015", "12", 31, "gs101"),
        DeviceTemplate("Pixel 7",        "google",   "Google",   "panther",   "PQ3A.230705.001", "13", 33, "gs201"),
        DeviceTemplate("Pixel 7 Pro",    "google",   "Google",   "cheetah",   "PQ3A.230705.001", "13", 33, "gs201"),
        DeviceTemplate("Pixel 8",        "google",   "Google",   "shiba",     "AP1A.240405.002", "14", 34, "zuma"),
        DeviceTemplate("Pixel 8 Pro",    "google",   "Google",   "husky",     "AP1A.240405.002", "14", 34, "zuma"),
        DeviceTemplate("SM-G998B",       "samsung",  "Samsung",  "p3s",       "SP1A.210812.016", "12", 31, "exynos2100"),
        DeviceTemplate("SM-S918B",       "samsung",  "Samsung",  "dm3q",      "TP1A.220624.014", "13", 33, "snapdragon8gen2"),
        DeviceTemplate("SM-A546B",       "samsung",  "Samsung",  "a54x",      "TP1A.220624.014", "13", 33, "exynos1380"),
        DeviceTemplate("SM-S928B",       "samsung",  "Samsung",  "e3q",       "UP1A.231005.007", "14", 34, "snapdragon8gen3"),
        DeviceTemplate("2201116SG",      "xiaomi",   "Xiaomi",   "taro",      "TKQ1.221013.002", "13", 33, "sm8475"),
        DeviceTemplate("23049PCD8G",     "xiaomi",   "Xiaomi",   "marble",    "TKQ1.221013.002", "13", 33, "sm7475"),
        DeviceTemplate("CPH2551",        "OPPO",     "OPPO",     "OP5929L1",  "TP1A.220624.014", "13", 33, "mt6983"),
        DeviceTemplate("CPH2609",        "OPPO",     "OPPO",     "OP5AF7L1",  "UP1A.231005.007", "14", 34, "sm8550"),
        DeviceTemplate("PGT-AN10",       "HUAWEI",   "HUAWEI",   "PAT-AN10",  "TP1A.220624.014", "12", 31, "kirin9000s"),
        DeviceTemplate("V2309A",         "vivo",     "vivo",     "PD2309",    "TP1A.220624.014", "13", 33, "sm8550"),
        DeviceTemplate("OnePlus 12",     "OnePlus",  "OnePlus",  "CPH2583",   "UP1A.231005.007", "14", 34, "sm8650"),
        DeviceTemplate("RMX3760",        "realme",   "realme",   "RE5C58",    "TP1A.220624.014", "13", 33, "sm7435"),
    )

    private val SECURITY_PATCHES = listOf(
        "2024-01-05", "2024-02-05", "2024-03-05",
        "2024-04-05", "2024-05-05", "2024-06-05",
        "2024-07-05", "2024-08-05", "2024-09-05",
        "2024-10-05", "2024-11-05", "2024-12-05",
        "2025-01-05", "2025-02-05", "2025-03-05",
    )

    fun random(): BUserProfileConfig {
        val template = DEVICES.random()
        val config = BUserProfileConfig()
        config.spoofModel        = template.model
        config.spoofBrand        = template.brand
        config.spoofManufacturer = template.manufacturer
        config.spoofDevice       = template.device
        config.spoofRelease      = template.release
        config.spoofSecurityPatch = SECURITY_PATCHES.random()
        config.spoofSerial       = randomSerial()
        config.spoofFingerprint  = buildFingerprint(template)
        return config
    }

    /** Clears all spoof fields — virtual app will use real device values. */
    fun reset(): BUserProfileConfig = BUserProfileConfig()

    // ── Format helpers ────────────────────────────────────────────────────────

    /**
     * Generates a realistic build fingerprint in the format:
     *   brand/product/device:release/buildId/buildNumber:type/tags
     */
    private fun buildFingerprint(t: DeviceTemplate): String {
        val buildNumber = randomBuildNumber()
        return "${t.brand}/${t.device}/${t.device}:${t.release}/${t.buildId}/${buildNumber}:user/release-keys"
    }

    /**
     * Random serial in the format used by most Android OEMs: 12 uppercase hex chars.
     */
    private fun randomSerial(): String {
        val chars = "0123456789ABCDEF"
        return (1..12).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Random build number: 7-digit integer (typical for incremental builds).
     */
    private fun randomBuildNumber(): String = Random.nextInt(1_000_000, 9_999_999).toString()
}
