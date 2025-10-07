package com.device.api;

import com.device.api.dto.DeviceRequestDto;
import com.device.api.model.Device;
import com.device.api.model.DeviceState;
import com.device.api.repository.DeviceRepository;
import com.device.api.service.DeviceService;
import com.device.api.exception.InvalidOperationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

class DeviceServiceTest {

    private DeviceRepository deviceRepository;
    private DeviceService deviceService;

    @BeforeEach
    void setUp() {
        deviceRepository = Mockito.mock(DeviceRepository.class);
        deviceService = new DeviceService();
        deviceService.deviceRepository = deviceRepository;
    }

    @Test
    void testCreateInactiveDevice() {
        DeviceRequestDto dto = new DeviceRequestDto();
        dto.setName("OldDevice");
        dto.setBrand("BrandX");
        dto.setState(DeviceState.INACTIVE);

        Device device = new Device();
        device.setId(2L);
        device.setName("OldDevice");
        device.setBrand("BrandX");
        device.setState(DeviceState.INACTIVE);

        Mockito.when(deviceRepository.save(any(Device.class))).thenReturn(device);

        var result = deviceService.createDevice(dto);
        assertEquals("OldDevice", result.getName());
        assertEquals(DeviceState.INACTIVE, result.getState());
    }

    @Test
    void testUpdateDeviceToInactive() {
        DeviceRequestDto updateDto = new DeviceRequestDto();
        updateDto.setName("Device2");
        updateDto.setBrand("BrandY");
        updateDto.setState(DeviceState.INACTIVE);

        Device existing = new Device();
        existing.setId(3L);
        existing.setName("Device2");
        existing.setBrand("BrandY");
        existing.setState(DeviceState.AVAILABLE);

        Mockito.when(deviceRepository.findById(3L)).thenReturn(Optional.of(existing));
        Mockito.when(deviceRepository.save(any(Device.class))).thenReturn(existing);

        var result = deviceService.updateDevice(3L, updateDto, false);
        assertEquals(DeviceState.INACTIVE, result.getState());
    }

    @Test
    void testGetDevicesByInactiveState() {
        Device inactive1 = new Device();
        inactive1.setId(4L);
        inactive1.setName("Inactive1");
        inactive1.setBrand("BrandZ");
        inactive1.setState(DeviceState.INACTIVE);

        Device inactive2 = new Device();
        inactive2.setId(5L);
        inactive2.setName("Inactive2");
        inactive2.setBrand("BrandY");
        inactive2.setState(DeviceState.INACTIVE);

        Mockito.when(deviceRepository.findByState(DeviceState.INACTIVE))
                .thenReturn(Arrays.asList(inactive1, inactive2));

        List<?> result = deviceService.getDevicesByState(DeviceState.INACTIVE);
        assertEquals(2, result.size());
    }

    @Test
    void testDeleteInactiveDevice() {
        Device inactive = new Device();
        inactive.setId(6L);
        inactive.setName("InactiveDel");
        inactive.setBrand("BrandDel");
        inactive.setState(DeviceState.INACTIVE);

        Mockito.when(deviceRepository.findById(6L)).thenReturn(Optional.of(inactive));
        Mockito.doNothing().when(deviceRepository).delete(inactive);

        assertDoesNotThrow(() -> deviceService.deleteDevice(6L));
    }

    @Test
    void testUpdateInactiveDeviceNameAndBrand() {
        DeviceRequestDto updateDto = new DeviceRequestDto();
        updateDto.setName("InactiveUpdated");
        updateDto.setBrand("InactiveBrand");
        updateDto.setState(DeviceState.INACTIVE);

        Device inactive = new Device();
        inactive.setId(7L);
        inactive.setName("InactiveOld");
        inactive.setBrand("OldBrand");
        inactive.setState(DeviceState.INACTIVE);

        Mockito.when(deviceRepository.findById(7L)).thenReturn(Optional.of(inactive));
        Mockito.when(deviceRepository.save(any(Device.class))).thenReturn(inactive);

        var result = deviceService.updateDevice(7L, updateDto, false);
        assertEquals("InactiveUpdated", result.getName());
        assertEquals("InactiveBrand", result.getBrand());
        assertEquals(DeviceState.INACTIVE, result.getState());
    }

    @Test
    void testCannotDeleteInUseDevice() {
        Device inUse = new Device();
        inUse.setId(8L);
        inUse.setName("InUseDevice");
        inUse.setBrand("BrandInUse");
        inUse.setState(DeviceState.IN_USE);

        Mockito.when(deviceRepository.findById(8L)).thenReturn(Optional.of(inUse));

        assertThrows(InvalidOperationException.class, () -> deviceService.deleteDevice(8L));
    }
}