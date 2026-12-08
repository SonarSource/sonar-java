package checks.security;

import android.bluetooth.BluetoothAdapter;
import android.content.ContentResolver;
import android.content.Context;
import android.net.wifi.WifiInfo;
import android.provider.Settings;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import androidx.ads.identifier.internal.HoldingConnectionClient;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class AndroidPersistentUniqueIdentifierCheckSample {

  class BluetoothAdapterTests {
    public static class NotTheRealBluetoothAdapter {
      public String getAddress() {
        return "00:00:00:00:00:00";
      }
    }

    public BluetoothAdapter fieldBluetoothAdapter = new BluetoothAdapter();
    public final BluetoothAdapter finalFieldBluetoothAdapter = new BluetoothAdapter();

    public void nonCompliantScenarios(BluetoothAdapter bluetoothAdapterParam) {
      bluetoothAdapterParam.getAddress();




      String multiple = bluetoothAdapterParam.getAddress() + (bluetoothAdapterParam.getAddress().toLowerCase());

      String withParentheses = ((bluetoothAdapterParam).getAddress());


      BluetoothAdapter localBluetoothAdapter = bluetoothAdapterParam;
      localBluetoothAdapter.getAddress();
      final BluetoothAdapter localFinalBluetoothAdapter = bluetoothAdapterParam;
      localFinalBluetoothAdapter.getAddress();
      String inlineBluetoothAdapter = new BluetoothAdapter().getAddress();
      fieldBluetoothAdapter.getAddress();
      finalFieldBluetoothAdapter.getAddress();

      bluetoothAdapterParam.getAddress();
      if (bluetoothAdapterParam != null) {
        bluetoothAdapterParam.getAddress();
      }
      Function<BluetoothAdapter, String> inLambda = (BluetoothAdapter ba) -> ba.getAddress();
      bluetoothAdapterParam.getAddress();

      // Method references
      Supplier<String> localGetAddressMethodRef = bluetoothAdapterParam::getAddress;

      localGetAddressMethodRef.get();
      var addressOrNull = Optional.ofNullable(bluetoothAdapterParam).map(BluetoothAdapter::getAddress);

    }

    public void compliantScenarios(
      BluetoothAdapter bluetoothAdapterFunParam,
      NotTheRealBluetoothAdapter notTheRealBluetoothAdapter
    ) {
      bluetoothAdapterFunParam.getState();
      bluetoothAdapterFunParam.toString();
      bluetoothAdapterFunParam.hashCode();
      bluetoothAdapterFunParam.equals(bluetoothAdapterFunParam);

      notTheRealBluetoothAdapter.getAddress();
    }
  }

  class WifiInfoTest {

    public void nonCompliantScenarios(WifiInfo wifiInfo) {
      wifiInfo.getMacAddress();

    }

    public void compliantScenarios(WifiInfo wifiInfo) {
      wifiInfo.getLostTxPacketsPerSecond();
      wifiInfo.setLostTxPacketsPerSecond(0.0);
    }
  }

  class TelephonyManagerTest {

    public void nonCompliantScenarios(TelephonyManager telephonyManager) {
      int slotIndex = 42;
      telephonyManager.getSimSerialNumber();

      telephonyManager.getDeviceId();
      telephonyManager.getDeviceId(slotIndex);
      telephonyManager.getImei();
      telephonyManager.getImei(slotIndex);
      telephonyManager.getMeid();
      telephonyManager.getMeid(slotIndex);
      telephonyManager.getLine1Number();
      telephonyManager.getLine1Number(slotIndex);
    }

    public void compliantScenarios(TelephonyManager telephonyManager) {
      telephonyManager.getPhoneCount();
      telephonyManager.getActiveModemCount();
    }
  }

  class SubscriptionManagerTest {

    public void nonCompliantScenarios(SubscriptionManager subscriptionManager, int source) {
      subscriptionManager.getPhoneNumber(1);

      subscriptionManager.getPhoneNumber(1, source);
    }

    public void compliantScenarios(SubscriptionManager subscriptionManager) {
      subscriptionManager.getActiveSubscriptionInfoCount();
    }
  }

  class AdvertisingIdClientTest {

    public void nonCompliantScenarios(
      Context context,
      com.google.android.gms.ads.identifier.AdvertisingIdClient.Info comGoogleAdvertisingIdClientInfo,
      androidx.ads.identifier.AdvertisingIdInfo androidxAdsAdvertisingIdInfo,
      HoldingConnectionClient holdingConnectionClient,
      com.huawei.hms.ads.identifier.AdvertisingIdClient.Info comHuaweiAdvertisingIdClientInfo
    ) {
      comGoogleAdvertisingIdClientInfo.getId();

      com.google.android.gms.ads.identifier.AdvertisingIdClient.getAdvertisingIdInfo(context).getId();

      androidxAdsAdvertisingIdInfo.getId();
      var advertisingIdInfo = androidx.ads.identifier.AdvertisingIdClient.getIdInfo(holdingConnectionClient);
      var androidxAdsAdvertisingId = advertisingIdInfo.getId();

      comHuaweiAdvertisingIdClientInfo.getId();
      com.huawei.hms.ads.identifier.AdvertisingIdClient.getAdvertisingIdInfo(context).getId();
    }

    public void compliantScenarios(
      com.google.android.gms.ads.identifier.AdvertisingIdClient.Info comGoogleAdvertisingIdClientInfo,
      androidx.ads.identifier.AdvertisingIdInfo androidxAdsAdvertisingIdInfo,
      com.huawei.hms.ads.identifier.AdvertisingIdClient.Info comHuaweiAdvertisingIdClientInfo
    ) {
      comGoogleAdvertisingIdClientInfo.isLimitAdTrackingEnabled();
      androidxAdsAdvertisingIdInfo.getProviderPackageName();
      comHuaweiAdvertisingIdClientInfo.isLimitAdTrackingEnabled();
    }
  }

  class SettingsSecureTest {

    public static class CustomSettingsSecure {
      public static final String ANDROID_ID = "android_id";

      public static String getString(ContentResolver contentResolver, String name) {
        throw new RuntimeException("not the real Settings.Secure.getString");
      }
    }

    public void nonCompliantScenarios(ContentResolver contentResolver) {
      Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID);

      Settings.Secure.getString(contentResolver, (Settings.Secure.ANDROID_ID));
      Settings.Secure.getString(contentResolver, "android_id");
      Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID);
      Settings.Secure.getString(contentResolver, Settings.ANDROID_ID);

      String localSettingName = Settings.Secure.ANDROID_ID;
      Settings.Secure.getString(contentResolver, localSettingName); // FN
      String finalLocalSettingName = Settings.Secure.ANDROID_ID;
      Settings.Secure.getString(contentResolver, finalLocalSettingName); // FN
      Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID.toString()); // FN
      java.util.function.BiFunction<ContentResolver, String, String> getString = Settings.Secure::getString;
      getString.apply(contentResolver, Settings.Secure.ANDROID_ID); // FN
      ((java.util.function.BiFunction<ContentResolver, String, String>) Settings.Secure::getString)
        .apply(contentResolver, Settings.Secure.ANDROID_ID); // FN
    }

    public void compliantScenarios(ContentResolver contentResolver) {
      Settings.Secure.getString(contentResolver, Settings.WIFI_WATCHDOG_PING_COUNT);
      Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID + "suffix");
      CustomSettingsSecure.getString(contentResolver, Settings.Secure.ANDROID_ID);
      Settings.Secure.putString(contentResolver, Settings.Secure.ANDROID_ID, "new value");
    }
  }
}
