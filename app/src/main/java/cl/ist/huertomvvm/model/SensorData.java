package cl.ist.huertomvvm.model;

public class SensorData {
    private float temperature;
    private float humidity;
    private float waterTemp;
    private float ph;
    private float tds;
    private float light;
    private boolean waterLevel;

    public SensorData() {}

    // Getters
    public float getTemperature() { return temperature; }
    public float getHumidity() { return humidity; }
    public float getWaterTemp() { return waterTemp; }
    public float getPh() { return ph; }
    public float getTds() { return tds; }
    public float getLight() { return light; }
    public boolean isWaterLevel() { return waterLevel; }

    // Setters
    public void setTemperature(float v) { temperature = v; }
    public void setHumidity(float v) { humidity = v; }
    public void setWaterTemp(float v) { waterTemp = v; }
    public void setPh(float v) { ph = v; }
    public void setTds(float v) { tds = v; }
    public void setLight(float v) { light = v; }
    public void setWaterLevel(boolean v) { waterLevel = v; }
}