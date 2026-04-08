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
        binding.etProduct.setText(config.spoofProduct ?: "")
        binding.etFingerprint.setText(config.spoofFingerprint ?: "")
        binding.etRelease.setText(config.spoofRelease ?: "")
        binding.etSecurityPatch.setText(config.spoofSecurityPatch ?: "")
        binding.etSerial.setText(config.spoofSerial ?: "")
        binding.etHardware.setText(config.spoofHardware ?: "")
        binding.etBoard.setText(config.spoofBoard ?: "")
        binding.etDisplay.setText(config.spoofDisplay ?: "")
        binding.etBuildId.setText(config.spoofBuildId ?: "")
        binding.etIncremental.setText(config.spoofIncremental ?: "")
        binding.etBuildTags.setText(config.spoofBuildTags ?: "")
        binding.etBuildType.setText(config.spoofBuildType ?: "")
        binding.etBuildTime.setText(config.spoofBuildTime ?: "")
        binding.etSdkInt.setText(config.spoofSdkInt ?: "")
        binding.etCodename.setText(config.spoofCodename ?: "")
        binding.etFirstSdkInt.setText(config.spoofFirstSdkInt ?: "")
        binding.etBaseband.setText(config.spoofBaseband ?: "")
        binding.etSalesCode.setText(config.spoofSalesCode ?: "")
        binding.etSalesRegion.setText(config.spoofSalesRegion ?: "")
        binding.etSalesCountry.setText(config.spoofSalesCountry ?: "")
        binding.etAndroidId.setText(config.spoofAndroidId ?: "")
        binding.etImei.setText(config.spoofImei ?: "")
        binding.etImsi.setText(config.spoofImsi ?: "")
        binding.etIccid.setText(config.spoofIccid ?: "")
        binding.etMac.setText(config.spoofMac ?: "")
        binding.etBluetoothMac.setText(config.spoofBluetoothMac ?: "")
        binding.etOperatorName.setText(config.spoofOperatorName ?: "")
        binding.etOperatorNumeric.setText(config.spoofOperatorNumeric ?: "")
        binding.etGlRenderer.setText(config.spoofGlRenderer ?: "")
        binding.etGlVendor.setText(config.spoofGlVendor ?: "")
        binding.etGlVersion.setText(config.spoofGlVersion ?: "")
        binding.etScreenWidth.setText(config.spoofScreenWidth ?: "")
        binding.etScreenHeight.setText(config.spoofScreenHeight ?: "")
        binding.etDensityDpi.setText(config.spoofDensityDpi ?: "")
        binding.etFocalLength.setText(config.spoofFocalLength ?: "")
        binding.etAperture.setText(config.spoofAperture ?: "")
        binding.etSensorWidth.setText(config.spoofSensorWidth ?: "")
        binding.etSensorHeight.setText(config.spoofSensorHeight ?: "")
        binding.etKernelVersion.setText(config.spoofKernelVersion ?: "")
        binding.etTotalRamMb.setText(config.spoofTotalRamMb ?: "")
        binding.etUserAgent.setText(config.spoofUserAgent ?: "")
        binding.etLatitude.setText(config.spoofLatitude ?: "")
        binding.etLongitude.setText(config.spoofLongitude ?: "")
        binding.etAltitude.setText(config.spoofAltitude ?: "")
        binding.etAccuracy.setText(config.spoofAccuracy ?: "")
        binding.etNoiseMeter.setText(config.spoofNoiseMeter ?: "")
        binding.etHiddenPackages.setText(config.spoofHiddenPackages ?: "")
        binding.switchXposedEnable.isChecked = config.xposedEnabled
        binding.switchXposedHide.isChecked   = config.hideXposed
    }

    private fun save() {
        val config = BUserProfileConfig()
        config.spoofModel         = binding.etModel.text?.toString()?.trim() ?: ""
        config.spoofBrand         = binding.etBrand.text?.toString()?.trim() ?: ""
        config.spoofManufacturer  = binding.etManufacturer.text?.toString()?.trim() ?: ""
        config.spoofDevice        = binding.etDevice.text?.toString()?.trim() ?: ""
        config.spoofProduct       = binding.etProduct.text?.toString()?.trim() ?: ""
        config.spoofFingerprint   = binding.etFingerprint.text?.toString()?.trim() ?: ""
        config.spoofRelease       = binding.etRelease.text?.toString()?.trim() ?: ""
        config.spoofSecurityPatch = binding.etSecurityPatch.text?.toString()?.trim() ?: ""
        config.spoofSerial        = binding.etSerial.text?.toString()?.trim() ?: ""
        config.spoofHardware      = binding.etHardware.text?.toString()?.trim() ?: ""
        config.spoofBoard         = binding.etBoard.text?.toString()?.trim() ?: ""
        config.spoofDisplay       = binding.etDisplay.text?.toString()?.trim() ?: ""
        config.spoofBuildId       = binding.etBuildId.text?.toString()?.trim() ?: ""
        config.spoofIncremental   = binding.etIncremental.text?.toString()?.trim() ?: ""
        config.spoofBuildTags     = binding.etBuildTags.text?.toString()?.trim() ?: ""
        config.spoofBuildType     = binding.etBuildType.text?.toString()?.trim() ?: ""
        config.spoofBuildTime     = binding.etBuildTime.text?.toString()?.trim() ?: ""
        config.spoofSdkInt        = binding.etSdkInt.text?.toString()?.trim() ?: ""
        config.spoofCodename      = binding.etCodename.text?.toString()?.trim() ?: ""
        config.spoofFirstSdkInt   = binding.etFirstSdkInt.text?.toString()?.trim() ?: ""
        config.spoofBaseband      = binding.etBaseband.text?.toString()?.trim() ?: ""
        config.spoofSalesCode     = binding.etSalesCode.text?.toString()?.trim() ?: ""
        config.spoofSalesRegion   = binding.etSalesRegion.text?.toString()?.trim() ?: ""
        config.spoofSalesCountry  = binding.etSalesCountry.text?.toString()?.trim() ?: ""
        config.spoofAndroidId     = binding.etAndroidId.text?.toString()?.trim() ?: ""
        config.spoofImei          = binding.etImei.text?.toString()?.trim() ?: ""
        config.spoofImsi          = binding.etImsi.text?.toString()?.trim() ?: ""
        config.spoofIccid         = binding.etIccid.text?.toString()?.trim() ?: ""
        config.spoofMac           = binding.etMac.text?.toString()?.trim() ?: ""
        config.spoofBluetoothMac  = binding.etBluetoothMac.text?.toString()?.trim() ?: ""
        config.spoofOperatorName    = binding.etOperatorName.text?.toString()?.trim() ?: ""
        config.spoofOperatorNumeric = binding.etOperatorNumeric.text?.toString()?.trim() ?: ""
        config.spoofGlRenderer    = binding.etGlRenderer.text?.toString()?.trim() ?: ""
        config.spoofGlVendor      = binding.etGlVendor.text?.toString()?.trim() ?: ""
        config.spoofGlVersion     = binding.etGlVersion.text?.toString()?.trim() ?: ""
        config.spoofScreenWidth   = binding.etScreenWidth.text?.toString()?.trim() ?: ""
        config.spoofScreenHeight  = binding.etScreenHeight.text?.toString()?.trim() ?: ""
        config.spoofDensityDpi    = binding.etDensityDpi.text?.toString()?.trim() ?: ""
        config.spoofFocalLength   = binding.etFocalLength.text?.toString()?.trim() ?: ""
        config.spoofAperture      = binding.etAperture.text?.toString()?.trim() ?: ""
        config.spoofSensorWidth   = binding.etSensorWidth.text?.toString()?.trim() ?: ""
        config.spoofSensorHeight  = binding.etSensorHeight.text?.toString()?.trim() ?: ""
        config.spoofKernelVersion = binding.etKernelVersion.text?.toString()?.trim() ?: ""
        config.spoofTotalRamMb    = binding.etTotalRamMb.text?.toString()?.trim() ?: ""
        config.spoofUserAgent     = binding.etUserAgent.text?.toString()?.trim() ?: ""
        config.spoofLatitude      = binding.etLatitude.text?.toString()?.trim() ?: ""
        config.spoofLongitude     = binding.etLongitude.text?.toString()?.trim() ?: ""
        config.spoofAltitude      = binding.etAltitude.text?.toString()?.trim() ?: ""
        config.spoofAccuracy      = binding.etAccuracy.text?.toString()?.trim() ?: ""
        config.spoofNoiseMeter    = binding.etNoiseMeter.text?.toString()?.trim() ?: ""
        config.spoofHiddenPackages = binding.etHiddenPackages.text?.toString()?.trim() ?: ""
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
