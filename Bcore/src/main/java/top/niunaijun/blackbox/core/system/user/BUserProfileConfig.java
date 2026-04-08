package top.niunaijun.blackbox.core.system.user;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Per-profile configuration for device spoofing and LSXposed/Xposed settings.
 * Each virtual user (profile) has its own isolated config stored at:
 *   blackbox/system/user/{userId}/profile.conf
 */
public class BUserProfileConfig implements Parcelable {

    // Device spoof fields — leave empty/null to inherit real device values
    public String spoofModel;        // ro.product.model
    public String spoofBrand;        // ro.product.brand
    public String spoofManufacturer; // ro.product.manufacturer
    public String spoofDevice;       // ro.product.device
    public String spoofFingerprint;  // ro.build.fingerprint
    public String spoofRelease;      // ro.build.version.release
    public String spoofSecurityPatch;// ro.build.version.security_patch
    public String spoofSerial;       // ro.serialno

    // Xposed/LSXposed settings per profile
    public boolean xposedEnabled;
    public boolean hideXposed;

    public BUserProfileConfig() {
    }

    /** Returns true if any device spoof field is configured. */
    public boolean hasSpoofConfig() {
        return (spoofModel != null && !spoofModel.isEmpty())
                || (spoofBrand != null && !spoofBrand.isEmpty())
                || (spoofFingerprint != null && !spoofFingerprint.isEmpty())
                || (spoofSerial != null && !spoofSerial.isEmpty());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(spoofModel);
        dest.writeString(spoofBrand);
        dest.writeString(spoofManufacturer);
        dest.writeString(spoofDevice);
        dest.writeString(spoofFingerprint);
        dest.writeString(spoofRelease);
        dest.writeString(spoofSecurityPatch);
        dest.writeString(spoofSerial);
        dest.writeByte((byte) (xposedEnabled ? 1 : 0));
        dest.writeByte((byte) (hideXposed ? 1 : 0));
    }

    protected BUserProfileConfig(Parcel in) {
        spoofModel = in.readString();
        spoofBrand = in.readString();
        spoofManufacturer = in.readString();
        spoofDevice = in.readString();
        spoofFingerprint = in.readString();
        spoofRelease = in.readString();
        spoofSecurityPatch = in.readString();
        spoofSerial = in.readString();
        xposedEnabled = in.readByte() != 0;
        hideXposed = in.readByte() != 0;
    }

    public static final Creator<BUserProfileConfig> CREATOR = new Creator<BUserProfileConfig>() {
        @Override
        public BUserProfileConfig createFromParcel(Parcel source) {
            return new BUserProfileConfig(source);
        }

        @Override
        public BUserProfileConfig[] newArray(int size) {
            return new BUserProfileConfig[size];
        }
    };

    @Override
    public String toString() {
        return "BUserProfileConfig{"
                + "model='" + spoofModel + '\''
                + ", brand='" + spoofBrand + '\''
                + ", fingerprint='" + spoofFingerprint + '\''
                + ", serial='" + spoofSerial + '\''
                + ", xposedEnabled=" + xposedEnabled
                + ", hideXposed=" + hideXposed
                + '}';
    }
}
