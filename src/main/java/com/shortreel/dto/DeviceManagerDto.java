package com.shortreel.dto;
import java.util.List;

public class DeviceManagerDto {
    public Integer deviceLimit;
    public Integer isMaster;
    public DeviceDto masterDevice;
    public List<DeviceDto> devices;
}
