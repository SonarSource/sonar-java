package checks;

import android.hardware.Sensor;
import android.hardware.SensorManager;

public class UseMotionSensorWithoutGyroscopeCheckSample {

  void nonCompliant(SensorManager sensorManager) {
    sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
    sensorManager.getDefaultSensor(11);

    sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR, true);
    sensorManager.getDefaultSensor(11, false);

  }

  void compliant(SensorManager sensorManager, int type) {
    sensorManager.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR);
    sensorManager.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR, true);
    sensorManager.getDefaultSensor(20);
    sensorManager.getDefaultSensor(20, false);
    sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
    sensorManager.getDefaultSensor(19);
    sensorManager.getDefaultSensor(type);
  }
}
