package com.umiot.microclimate.repository;

import com.umiot.microclimate.entity.SelfDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SelfDeviceRepository extends JpaRepository<SelfDevice, String> {

    SelfDevice findByTid(String tid);

    List<SelfDevice> findAllByOrderByLastSeenAtDesc();
}
