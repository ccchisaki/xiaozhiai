package com.atguigu.xiaozhi.service;

import com.atguigu.xiaozhi.entity.Appointment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Optional;

public interface AppointmentService extends IService<Appointment> {

    Optional<Appointment> findMatching(Appointment appointment);
}
