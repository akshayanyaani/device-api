package com.device.api.service;

import com.device.api.dto.DeviceRequestDto;
import com.device.api.dto.DeviceResponseDto;
import com.device.api.exception.InvalidOperationException;
import com.device.api.exception.ResourceNotFoundException;
import com.device.api.model.Device;
import com.device.api.model.DeviceState;
import com.device.api.repository.DeviceRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeviceService {

    @Autowired
    public DeviceRepository deviceRepository;

    private DeviceResponseDto toDto(Device device) {
        DeviceResponseDto dto = new DeviceResponseDto();
        dto.setId(device.getId());
        dto.setName(device.getName());
        dto.setBrand(device.getBrand());
        dto.setState(device.getState());
        dto.setCreationTime(device.getCreationTime());
        return dto;
    }

    public DeviceResponseDto createDevice(@Valid DeviceRequestDto request) {
        Device device = new Device();
        device.setName(request.getName());
        device.setBrand(request.getBrand());
        device.setState(request.getState());
        deviceRepository.save(device);
        return toDto(device);
    }

    public DeviceResponseDto getDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        return toDto(device);
    }

    public List<DeviceResponseDto> getAllDevices() {
        return deviceRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<DeviceResponseDto> getDevicesByBrand(String brand) {
        return deviceRepository.findByBrand(brand).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<DeviceResponseDto> getDevicesByState(DeviceState state) {
        return deviceRepository.findByState(state).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public DeviceResponseDto updateDevice(Long id, DeviceRequestDto request, boolean partial) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));

        // Creation time cannot be updated (handled by JPA, updatable=false)

        // Name and brand cannot be updated if device is IN_USE
        if (device.getState() == DeviceState.IN_USE) {
            if (request.getName() != null && !request.getName().equals(device.getName())) {
                throw new InvalidOperationException("Cannot update name when device is IN_USE");
            }
            if (request.getBrand() != null && !request.getBrand().equals(device.getBrand())) {
                throw new InvalidOperationException("Cannot update brand when device is IN_USE");
            }
        }

        if (!partial || request.getName() != null) device.setName(request.getName());
        if (!partial || request.getBrand() != null) device.setBrand(request.getBrand());
        if (!partial || request.getState() != null) device.setState(request.getState());

        deviceRepository.save(device);
        return toDto(device);
    }

    public void deleteDevice(Long id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Device not found"));
        if (device.getState() == DeviceState.IN_USE) {
            throw new InvalidOperationException("Cannot delete device when IN_USE");
        }
        deviceRepository.delete(device);
    }
}