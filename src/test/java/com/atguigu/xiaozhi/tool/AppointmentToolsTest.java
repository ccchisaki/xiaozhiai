package com.atguigu.xiaozhi.tool;

import com.atguigu.xiaozhi.entity.Appointment;
import com.atguigu.xiaozhi.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppointmentToolsTest {

    private AppointmentService appointmentService;
    private AppointmentTools tools;

    @BeforeEach
    void setUp() {
        appointmentService = mock(AppointmentService.class);
        tools = new AppointmentTools(appointmentService);
    }

    @Test
    void shouldRejectInvalidIdCard() {
        Appointment appointment = validAppointment();
        appointment.setIdCard("123");

        assertThat(tools.bookAppointment(appointment)).contains("身份证号格式不正确");
    }

    @Test
    void shouldBookWhenNoDuplicateExists() {
        when(appointmentService.findMatching(any())).thenReturn(Optional.empty());
        when(appointmentService.save(any())).thenReturn(true);

        assertThat(tools.bookAppointment(validAppointment())).contains("预约成功");
    }

    @Test
    void shouldNotBookDuplicateAppointment() {
        Appointment appointment = validAppointment();
        when(appointmentService.findMatching(any())).thenReturn(Optional.of(appointment));

        assertThat(tools.bookAppointment(appointment)).contains("请勿重复预约");
    }

    private Appointment validAppointment() {
        return new Appointment(null, "张三", "110101199001011234", "神经内科",
                "2026-08-18", "上午", "张医生");
    }
}
