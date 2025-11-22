package com.agro.control_asistencia_backend.attendance.model.dto;

public class AttendanceCheckRequestDTO {

    private String deviceId; // ID del dispositivo que toma la asistencia
    private String location; // Ubicación GPS/IP del marcaje

    // Constructor vacío
    public AttendanceCheckRequestDTO() {}

    // Getters y Setters...
    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
