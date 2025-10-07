package com.device.api.controller;

import com.device.api.dto.DeviceRequestDto;
import com.device.api.dto.DeviceResponseDto;
import com.device.api.model.DeviceState;
import com.device.api.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping
    public DeviceResponseDto createDevice(@Valid @RequestBody DeviceRequestDto request) {
        return deviceService.createDevice(request);
    }

    @GetMapping("/{id}")
    public DeviceResponseDto getDevice(@PathVariable Long id) {
        return deviceService.getDevice(id);
    }

    @GetMapping
    public List<DeviceResponseDto> getAllDevices() {
        return deviceService.getAllDevices();
    }

    @GetMapping("/brand/{brand}")
    public List<DeviceResponseDto> getByBrand(@PathVariable String brand) {
        return deviceService.getDevicesByBrand(brand);
    }

    @GetMapping("/state/{state}")
    public List<DeviceResponseDto> getByState(@PathVariable DeviceState state) {
        return deviceService.getDevicesByState(state);
    }

    @PutMapping("/{id}")
    public DeviceResponseDto updateDevice(@PathVariable Long id, @Valid @RequestBody DeviceRequestDto request) {
        return deviceService.updateDevice(id, request, false);
    }

    @DeleteMapping("/{id}")
    public void deleteDevice(@PathVariable Long id) {
        deviceService.deleteDevice(id);
    }
}