package com.atguigu.xiaozhi.service.impl;

import com.atguigu.xiaozhi.entity.Appointment;
import com.atguigu.xiaozhi.mapper.AppointmentMapper;
import com.atguigu.xiaozhi.service.AppointmentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentMapper, Appointment>
        implements AppointmentService {

    @Override
    public Optional<Appointment> findMatching(Appointment appointment) {
        LambdaQueryWrapper<Appointment> query = new LambdaQueryWrapper<Appointment>()
                .eq(Appointment::getUsername, appointment.getUsername())
                .eq(Appointment::getIdCard, appointment.getIdCard())
                .eq(Appointment::getDepartment, appointment.getDepartment())
                .eq(Appointment::getDate, appointment.getDate())
                .eq(Appointment::getTime, appointment.getTime())
                .eq(appointment.getDoctorName() != null && !appointment.getDoctorName().isBlank(),
                        Appointment::getDoctorName, appointment.getDoctorName())
                .last("LIMIT 1");
        return Optional.ofNullable(baseMapper.selectOne(query));
    }
}
