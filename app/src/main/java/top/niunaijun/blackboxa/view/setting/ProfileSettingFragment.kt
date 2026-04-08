package top.niunaijun.blackboxa.view.setting

import android.os.Bundle
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.core.system.user.BUserProfileConfig
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.util.toast

/**
 * Per-profile settings fragment — device spoof + Xposed toggle for one virtual user.
 * Opened via SettingActivity.startForProfile(context, userId).
 */
class ProfileSettingFragment : PreferenceFragmentCompat() {

    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        userId = arguments?.getInt(ARG_USER_ID, 0) ?: 0
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.profile_setting, rootKey)
        loadAndBindConfig()
    }

    private fun loadAndBindConfig() {
        // Load current config for this profile (runs on calling thread — OK for prefs screen)
        val config = BlackBoxCore.get().getProfileConfig(userId) ?: BUserProfileConfig()

        bindSpoof("spoof_model",          config.spoofModel)          { c, v -> c.spoofModel = v }
        bindSpoof("spoof_brand",          config.spoofBrand)          { c, v -> c.spoofBrand = v }
        bindSpoof("spoof_manufacturer",   config.spoofManufacturer)   { c, v -> c.spoofManufacturer = v }
        bindSpoof("spoof_device",         config.spoofDevice)         { c, v -> c.spoofDevice = v }
        bindSpoof("spoof_fingerprint",    config.spoofFingerprint)    { c, v -> c.spoofFingerprint = v }
        bindSpoof("spoof_release",        config.spoofRelease)        { c, v -> c.spoofRelease = v }
        bindSpoof("spoof_security_patch", config.spoofSecurityPatch)  { c, v -> c.spoofSecurityPatch = v }
        bindSpoof("spoof_serial",         config.spoofSerial)         { c, v -> c.spoofSerial = v }

        bindSwitch("spoof_xposed_enable", config.xposedEnabled) { c, v -> c.xposedEnabled = v }
        bindSwitch("spoof_xposed_hide",   config.hideXposed)    { c, v -> c.hideXposed = v }
    }

    /**
     * Binds an EditTextPreference: shows current value as summary, saves on change.
     * setter — lambda that applies the new string value to a mutable config copy.
     */
    private fun bindSpoof(
        key: String,
        current: String?,
        setter: (BUserProfileConfig, String) -> Unit
    ) {
        val pref = findPreference<EditTextPreference>(key) ?: return
        pref.text = current ?: ""
        pref.summary = if (current.isNullOrEmpty()) getString(R.string.spoof_hint_empty) else current

        pref.setOnPreferenceChangeListener { _, newValue ->
            val value = (newValue as? String) ?: ""
            pref.summary = if (value.isEmpty()) getString(R.string.spoof_hint_empty) else value
            saveConfig { setter(it, value) }
            true
        }
    }

    /**
     * Binds a SwitchPreferenceCompat: saves on toggle.
     */
    private fun bindSwitch(
        key: String,
        current: Boolean,
        setter: (BUserProfileConfig, Boolean) -> Unit
    ) {
        val pref = findPreference<SwitchPreferenceCompat>(key) ?: return
        pref.isChecked = current
        pref.setOnPreferenceChangeListener { _, newValue ->
            saveConfig { setter(it, newValue as Boolean) }
            toast(R.string.restart_module)
            true
        }
    }

    /**
     * Loads latest config, applies mutation via [mutate], then saves back.
     * This keeps each pref save atomic without requiring a "Save" button.
     */
    private fun saveConfig(mutate: (BUserProfileConfig) -> Unit) {
        val config = BlackBoxCore.get().getProfileConfig(userId) ?: BUserProfileConfig()
        mutate(config)
        BlackBoxCore.get().setProfileConfig(userId, config)
    }

    companion object {
        private const val ARG_USER_ID = "userId"

        fun newInstance(userId: Int): ProfileSettingFragment {
            return ProfileSettingFragment().apply {
                arguments = Bundle().apply { putInt(ARG_USER_ID, userId) }
            }
        }
    }
}
