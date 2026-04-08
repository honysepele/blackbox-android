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
        val product: String,
        val buildId: String,
        val release: String,
        val sdkInt: Int,
        val firstSdkInt: Int,    // ro.product.first_api_level
        val hardware: String,
        val board: String,
        val baseband: String,    // gsm.version.baseband prefix (random suffix appended)
        val glRenderer: String,
        val glVendor: String,
    )

    private val DEVICES = listOf(
        //                model            brand       mfr         device       product         buildId              rel  sdk fst  hw              board           baseband prefix      glRenderer              glVendor
        DeviceTemplate("Pixel 6",        "google",   "Google",   "oriole",    "oriole",      "SP1A.210812.015", "12", 31, 30, "gs101",        "gs101",        "g5123b-",             "Mali-G78 MP20",       "ARM"),
        DeviceTemplate("Pixel 6 Pro",    "google",   "Google",   "raven",     "raven",       "SP1A.210812.015", "12", 31, 30, "gs101",        "gs101",        "g5123b-",             "Mali-G78 MP20",       "ARM"),
        DeviceTemplate("Pixel 7",        "google",   "Google",   "panther",   "panther",     "PQ3A.230705.001", "13", 33, 31, "gs201",        "gs201",        "g5300b-",             "Mali-G710 MC10",      "ARM"),
        DeviceTemplate("Pixel 7 Pro",    "google",   "Google",   "cheetah",   "cheetah",     "PQ3A.230705.001", "13", 33, 31, "gs201",        "gs201",        "g5300b-",             "Mali-G710 MC10",      "ARM"),
        DeviceTemplate("Pixel 8",        "google",   "Google",   "shiba",     "shiba",       "AP1A.240405.002", "14", 34, 33, "zuma",         "zuma",         "zuma-",               "Mali-G715 MC7",       "ARM"),
        DeviceTemplate("Pixel 8 Pro",    "google",   "Google",   "husky",     "husky",       "AP1A.240405.002", "14", 34, 33, "zuma",         "zuma",         "zuma-",               "Mali-G715 MC7",       "ARM"),
        DeviceTemplate("SM-G998B",       "samsung",  "Samsung",  "p3s",       "p3sxxx",      "SP1A.210812.016", "12", 31, 30, "exynos2100",   "exynos2100",   "g0s-G998BXXU",        "Mali-G78 MP14",       "ARM"),
        DeviceTemplate("SM-S911B",       "samsung",  "Samsung",  "b0q",       "b0qxxx",      "TP1A.220624.014", "13", 33, 31, "qcom",         "kalama",       "g0s-S911BXXU",        "Adreno (TM) 740",     "Qualcomm"),
        DeviceTemplate("SM-S918B",       "samsung",  "Samsung",  "dm3q",      "dm3qxxx",     "TP1A.220624.014", "13", 33, 31, "qcom",         "kalama",       "g0s-S918BXXU",        "Adreno (TM) 740",     "Qualcomm"),
        DeviceTemplate("SM-A546B",       "samsung",  "Samsung",  "a54x",      "a54xexx",     "TP1A.220624.014", "13", 33, 31, "exynos1380",   "exynos1380",   "g0s-A546BXXU",        "Mali-G68 MP5",        "ARM"),
        DeviceTemplate("SM-S928B",       "samsung",  "Samsung",  "e3q",       "e3qxxx",      "UP1A.231005.007", "14", 34, 33, "qcom",         "pineapple",    "g0s-S928BXXU",        "Adreno (TM) 750",     "Qualcomm"),
        DeviceTemplate("2201116SG",      "xiaomi",   "Xiaomi",   "taro",      "taro",        "TKQ1.221013.002", "13", 33, 31, "sm8475",       "taro",         "MPSS.HI.3.1-",        "Adreno (TM) 730",     "Qualcomm"),
        DeviceTemplate("23049PCD8G",     "xiaomi",   "Xiaomi",   "marble",    "marble",      "TKQ1.221013.002", "13", 33, 31, "sm7475",       "marble",       "MPSS.HI.3.1-",        "Adreno (TM) 642L",    "Qualcomm"),
        DeviceTemplate("CPH2551",        "OPPO",     "OPPO",     "OP5929L1",  "OP5929L1",    "TP1A.220624.014", "13", 33, 31, "mt6983",       "mt6983",       "MOLY.LR13.W1650",     "Mali-G610 MC6",       "ARM"),
        DeviceTemplate("CPH2609",        "OPPO",     "OPPO",     "OP5AF7L1",  "OP5AF7L1",    "UP1A.231005.007", "14", 34, 33, "qcom",         "sm8550",       "MPSS.HI.3.2-",        "Adreno (TM) 740",     "Qualcomm"),
        DeviceTemplate("V2309A",         "vivo",     "vivo",     "PD2309",    "PD2309",      "TP1A.220624.014", "13", 33, 31, "qcom",         "sm8550",       "MPSS.HI.3.2-",        "Adreno (TM) 740",     "Qualcomm"),
        DeviceTemplate("OnePlus 12",     "OnePlus",  "OnePlus",  "CPH2583",   "CPH2583",     "UP1A.231005.007", "14", 34, 33, "qcom",         "pineapple",    "MPSS.HI.3.3-",        "Adreno (TM) 750",     "Qualcomm"),
        DeviceTemplate("RMX3760",        "realme",   "realme",   "RE5C58",    "RE5C58",      "TP1A.220624.014", "13", 33, 31, "sm7435",       "sm7435",       "MPSS.HI.3.1-",        "Adreno (TM) 610",     "Qualcomm"),
    )

    private val SECURITY_PATCHES = listOf(
        "2024-01-05", "2024-02-05", "2024-03-05",
        "2024-04-05", "2024-05-05", "2024-06-05",
        "2024-07-05", "2024-08-05", "2024-09-05",
        "2024-10-05", "2024-11-05", "2024-12-05",
        "2025-01-05", "2025-02-05", "2025-03-05",
    )

    // Major US/EU carriers: name to MCC+MNC
    private val OPERATORS = listOf(
        Pair("T-Mobile",   "310260"),
        Pair("AT&T",       "310410"),
        Pair("Verizon",    "311480"),
        Pair("Vodafone",   "234015"),
        Pair("Orange",     "208010"),
        Pair("Deutsche Telekom", "262001"),
        Pair("SoftBank",   "440020"),
        Pair("KDDI",       "440050"),
    )

    fun random(): BUserProfileConfig {
        val template = DEVICES.random()
        val config = BUserProfileConfig()

        // Build Identity
        config.spoofModel         = template.model
        config.spoofBrand         = template.brand
        config.spoofManufacturer  = template.manufacturer
        config.spoofDevice        = template.device
        config.spoofProduct       = template.product
        config.spoofRelease       = template.release
        config.spoofSecurityPatch = SECURITY_PATCHES.random()
        config.spoofSerial        = randomSerial()
        config.spoofHardware      = template.hardware
        config.spoofBoard         = template.board
        config.spoofSdkInt        = template.sdkInt.toString()
        config.spoofFirstSdkInt   = template.firstSdkInt.toString()
        config.spoofCodename      = "REL"
        config.spoofBaseband      = template.baseband + randomBuildNumber()
        config.spoofBuildId       = template.buildId
        config.spoofBuildTags     = "release-keys"
        config.spoofBuildType     = "user"
        val buildNumber = randomBuildNumber()
        config.spoofIncremental   = buildNumber
        config.spoofBuildTime     = randomBuildTime()
        config.spoofDisplay       = "${template.buildId}.${buildNumber}"
        config.spoofFingerprint   = buildFingerprint(template, buildNumber)

        // Identifiers
        config.spoofAndroidId = randomAndroidId()
        config.spoofImei      = randomImei()
        config.spoofImsi      = randomImsi()
        config.spoofIccid     = randomIccid()

        // Network
        config.spoofMac            = randomMac()
        config.spoofBluetoothMac   = randomMac()
        val operator = OPERATORS.random()
        config.spoofOperatorName    = operator.first
        config.spoofOperatorNumeric = operator.second

        // OpenGL / GPU
        config.spoofGlRenderer = template.glRenderer
        config.spoofGlVendor   = template.glVendor
        config.spoofGlVersion  = randomGlVersion(template.glVendor)

        // Display (typical flagship resolutions matching template)
        val (sw, sh, dpi) = screenSpecFor(template.model)
        config.spoofScreenWidth  = sw
        config.spoofScreenHeight = sh
        config.spoofDensityDpi   = dpi

        // Camera (typical flagship specs)
        val (fl, ap, senW, senH) = cameraSpecFor(template.glVendor)
        config.spoofFocalLength  = fl
        config.spoofAperture     = ap
        config.spoofSensorWidth  = senW
        config.spoofSensorHeight = senH

        // Native
        config.spoofKernelVersion = kernelVersionFor(template.hardware)
        config.spoofTotalRamMb    = ramMbFor(template.model)

        // WebView UA — derived from model + release
        config.spoofUserAgent = buildUserAgent(template.model, template.release, buildNumber, template.buildId)

        return config
    }

    /** Clears all spoof fields — virtual app will use real device values. */
    fun reset(): BUserProfileConfig = BUserProfileConfig()

    // ── Format helpers ────────────────────────────────────────────────────────

    /**
     * Generates a realistic build fingerprint in the format:
     *   brand/product/device:release/buildId/buildNumber:type/tags
     */
    private fun buildFingerprint(t: DeviceTemplate, buildNumber: String): String {
        return "${t.brand}/${t.product}/${t.device}:${t.release}/${t.buildId}/${buildNumber}:user/release-keys"
    }

    /**
     * Random serial: 12 uppercase hex chars (format used by most Android OEMs).
     */
    private fun randomSerial(): String {
        val chars = "0123456789ABCDEF"
        return (1..12).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * Random build number: 7-digit integer (typical for incremental builds).
     */
    private fun randomBuildNumber(): String = Random.nextInt(1_000_000, 9_999_999).toString()

    /**
     * Android ID: exactly 16 lowercase hex characters [0-9a-f]{16}.
     */
    private fun randomAndroidId(): String {
        val chars = "0123456789abcdef"
        return (1..16).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    /**
     * IMEI: 15 digits with valid Luhn checksum.
     * TAC prefix (8 digits) followed by SNR (6 digits) + Luhn check digit.
     */
    private fun randomImei(): String {
        // Common TAC prefixes for realistic-looking IMEIs
        val tacPrefixes = listOf("35", "86", "35", "49", "35")
        val tac = tacPrefixes.random() + (100_000..999_999).random().toString()
        val snr = (100_000..999_999).random().toString()
        val base = tac + snr  // 14 digits
        val check = luhnCheckDigit(base)
        return base + check
    }

    private fun luhnCheckDigit(digits: String): Int {
        var sum = 0
        digits.reversed().forEachIndexed { i, c ->
            var d = c.digitToInt()
            if (i % 2 == 0) { d *= 2; if (d > 9) d -= 9 }
            sum += d
        }
        return (10 - (sum % 10)) % 10
    }

    /**
     * IMSI: 15 digits — MCC(3) + MNC(2-3) + subscriber(9-10).
     */
    private fun randomImsi(): String {
        val mccMnc = listOf("310260", "310410", "311480", "234015", "208010").random()
        val subscriber = (100_000_000..999_999_999).random().toString()
        return (mccMnc + subscriber).take(15).padEnd(15, '0')
    }

    /**
     * ICCID: 19–20 digits. Format: MII(2) + country(2) + issuer(4) + account(12) + check(1).
     */
    private fun randomIccid(): String {
        val mii = "89"  // Telecom industry
        val countryCode = listOf("01", "44", "49", "33", "81").random()
        val issuer = (1000..9999).random().toString()
        val account = (100_000_000_000L..999_999_999_999L).random().toString()
        val base = mii + countryCode + issuer + account  // 19 chars
        return base + luhnCheckDigit(base)
    }

    /**
     * MAC address: XX:XX:XX:XX:XX:XX with locally administered bit cleared (unicast).
     */
    private fun randomMac(): String {
        return (0..5).map {
            val byte = Random.nextInt(256)
            // Clear multicast bit (LSB of first octet) for valid unicast
            val cleaned = if (it == 0) byte and 0xFE else byte
            "%02X".format(cleaned)
        }.joinToString(":")
    }

    /**
     * Build time as epoch milliseconds (Long stored as String).
     * Random date between 2021 and 2024.
     */
    private fun randomBuildTime(): String {
        val start = 1_609_459_200_000L // 2021-01-01
        val end   = 1_735_689_600_000L // 2025-01-01
        return (start + Random.nextLong(end - start)).toString()
    }

    /**
     * OpenGL ES version string matching the vendor's typical format.
     */
    private fun randomGlVersion(vendor: String): String {
        return when (vendor) {
            "ARM"      -> "OpenGL ES 3.2 v1.r${Random.nextInt(20, 35)}p0-01eac0"
            "Qualcomm" -> "OpenGL ES 3.2 V@${Random.nextInt(500, 620)}.0"
            else       -> "OpenGL ES 3.2"
        }
    }

    /** Returns (width, height, densityDpi) as Strings for a given model. */
    private fun screenSpecFor(model: String): Triple<String, String, String> = when {
        model.startsWith("Pixel 6")     -> Triple("1080", "2400", "411")
        model.startsWith("Pixel 7")     -> Triple("1080", "2400", "416")
        model.startsWith("Pixel 8")     -> Triple("1080", "2400", "428")
        model.startsWith("SM-G998")     -> Triple("1440", "3200", "563")
        model.startsWith("SM-S911")     -> Triple("1080", "2340", "425")
        model.startsWith("SM-S918")     -> Triple("1080", "2340", "393")
        model.startsWith("SM-S928")     -> Triple("1440", "3088", "505")
        model.startsWith("SM-A546")     -> Triple("1080", "2340", "390")
        model.startsWith("OnePlus 12")  -> Triple("1440", "3168", "510")
        else                            -> Triple("1080", "2400", "420")
    }

    /** Returns (focalLength, aperture, sensorWidth, sensorHeight) for a given GPU vendor (proxy for chip tier). */
    private fun cameraSpecFor(glVendor: String): Array<String> = when (glVendor) {
        "Qualcomm" -> arrayOf("2.2", "1.8", "9.52", "7.14")  // flagship Snapdragon
        "ARM"      -> arrayOf("2.4", "1.8", "8.64", "6.48")  // flagship Exynos/MediaTek
        else       -> arrayOf("2.4", "2.0", "6.40", "4.80")
    }

    /** Returns a realistic /proc/version string for the given hardware identifier. */
    private fun kernelVersionFor(hw: String): String {
        val ver = when {
            hw.contains("gs")       -> "5.10.${Random.nextInt(100, 200)}-android13-${Random.nextInt(1, 9)}"
            hw.contains("qcom")
                || hw.startsWith("sm") -> "5.15.${Random.nextInt(41, 120)}-android13-${Random.nextInt(1, 9)}"
            hw.contains("exynos")   -> "5.10.${Random.nextInt(100, 200)}-android13-${Random.nextInt(1, 9)}"
            hw.contains("mt")       -> "5.15.${Random.nextInt(41, 100)}-android13-${Random.nextInt(1, 9)}"
            hw.contains("kirin")    -> "4.19.${Random.nextInt(100, 200)}-android10-${Random.nextInt(1, 9)}"
            else                    -> "5.15.${Random.nextInt(41, 120)}-android13-${Random.nextInt(1, 9)}"
        }
        val hash = (0..7).map { "0123456789abcdef"[Random.nextInt(16)] }.joinToString("")
        return "$ver-g${hash}"
    }

    /** Returns a realistic RAM value in MB based on flagship tier. */
    private fun ramMbFor(model: String): String = when {
        model.startsWith("Pixel 6")    -> listOf("7865", "11444").random()
        model.startsWith("Pixel 7")    -> listOf("7865", "11444").random()
        model.startsWith("Pixel 8")    -> listOf("7865", "11444").random()
        model.startsWith("SM-G998")    -> listOf("11444", "11444").random()
        model.startsWith("SM-S91")     -> listOf("7862", "11444").random()
        model.startsWith("SM-S928")    -> listOf("11444", "15616").random()
        model.startsWith("OnePlus 12") -> listOf("11444", "15616").random()
        else                           -> listOf("7865", "11444").random()
    }

    /** Builds a realistic WebView UA string. */
    private fun buildUserAgent(model: String, release: String, buildNumber: String, buildId: String): String {
        val chromeVer = "${Random.nextInt(114, 124)}.0.${Random.nextInt(5000, 6000)}.${Random.nextInt(100, 200)}"
        return "Mozilla/5.0 (Linux; Android $release; $model Build/$buildId; wv) " +
               "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 " +
               "Chrome/$chromeVer Mobile Safari/537.36"
    }
}
