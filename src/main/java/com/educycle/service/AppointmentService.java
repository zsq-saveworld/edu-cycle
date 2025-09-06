package com.educycle.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.educycle.entity.Appointment;

public interface AppointmentService extends IService<Appointment> {
    Appointment getOne(Appointment appointment);
}