package top.niunaijun.blackboxa.view.setting

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.core.system.user.BUserProfileConfig
import top.niunaijun.blackboxa.R
import top.niunaijun.blackboxa.databinding.ActivityDeviceSpoofBinding
import top.niunaijun.blackboxa.util.inflate
import top.niunaijun.blackboxa.util.toast
import top.niunaijun.blackboxa.view.base.BaseActivity

class DeviceSpoofActivity : BaseActivity() {

    private val binding: ActivityDeviceSpoofBinding by inflate()
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        userId = intent.getIntExtra(EXTRA_USER_ID, 0)
        initToolbar(binding.toolbarLayout.toolbar, R.string.device_spoof, true)
        binding.toolbarLayout.toolbar.title = getString(R.string.profile_settings, userId)

        loadConfig()
        binding.btnRandom.setOnClickListener { applyConfig(DeviceSpoofRandomizer.random()) }
        binding.btnReset.setOnClickListener  { applyConfig(DeviceSpoofRandomizer.reset()) }
        binding.btnSave.setOnClickListener   { save() }
    }

    private fun loadConfig() {
        val config = BlackBoxCore.get().getProfileConfig(userId) ?: BUserProfileConfig()
        applyConfig(config)
    }

    /** Fill all fields from a config object (used for load, random, reset). */
    private fun applyConfig(config: BUserProfileConfig) {
        binding.etModel.setText(config.spoofModel ?: "")
        binding.etBrand.setText(config.spoofBrand ?: "")
        binding.etManufacturer.setText(config.spoofManufacturer ?: "")
        binding.etDevice.setText(config.spoofDevice ?: "")
        binding.etFingerprint.setText(config.spoofFingerprint ?: "")
        binding.etRelease.setText(config.spoofRelease ?: "")
        binding.etSecurityPatch.setText(config.spoofSecurityPatch ?: "")
        binding.etSerial.setText(config.spoofSerial ?: "")
        binding.switchXposedEnable.isChecked = config.xposedEnabled
        binding.switchXposedHide.isChecked   = config.hideXposed
    }

    private fun save() {
        val config = BUserProfileConfig()
        config.spoofModel         = binding.etModel.text?.toString()?.trim() ?: ""
        config.spoofBrand         = binding.etBrand.text?.toString()?.trim() ?: ""
        config.spoofManufacturer  = binding.etManufacturer.text?.toString()?.trim() ?: ""
        config.spoofDevice        = binding.etDevice.text?.toString()?.trim() ?: ""
        config.spoofFingerprint   = binding.etFingerprint.text?.toString()?.trim() ?: ""
        config.spoofRelease       = binding.etRelease.text?.toString()?.trim() ?: ""
        config.spoofSecurityPatch = binding.etSecurityPatch.text?.toString()?.trim() ?: ""
        config.spoofSerial        = binding.etSerial.text?.toString()?.trim() ?: ""
        config.xposedEnabled      = binding.switchXposedEnable.isChecked
        config.hideXposed         = binding.switchXposedHide.isChecked
        BlackBoxCore.get().setProfileConfig(userId, config)
        toast(R.string.restart_module)
        finish()
    }

    companion object {
        private const val EXTRA_USER_ID = "userId"

        fun start(context: Context, userId: Int) {
            context.startActivity(Intent(context, DeviceSpoofActivity::class.java).apply {
                putExtra(EXTRA_USER_ID, userId)
            })
        }
    }
}
