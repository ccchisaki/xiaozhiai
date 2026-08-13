package com.atguigu.xiaozhi.tool;

import com.atguigu.xiaozhi.entity.Appointment;
import com.atguigu.xiaozhi.service.AppointmentService;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@Component
@RequiredArgsConstructor
public class AppointmentTools {

    private final AppointmentService appointmentService;

    @Tool(name = "预约挂号", value = "先查询号源并让用户确认全部预约信息；仅在用户明确确认后调用。未指定医生时，应先从知识库推荐医生。")
    @Transactional
    public String bookAppointment(Appointment appointment) {
        String validationError = validate(appointment);
        if (validationError != null) {
            return validationError;
        }
        if (appointmentService.findMatching(appointment).isPresent()) {
            return "您在相同科室和时段已有预约，请勿重复预约。";
        }
        if (!queryDepartment(appointment.getDepartment(), appointment.getDate(),
                appointment.getTime(), appointment.getDoctorName())) {
            return "当前条件没有可用号源，请更换日期、时段或医生。";
        }
        appointment.setId(null);
        return appointmentService.save(appointment)
                ? "预约成功。预约详情：" + appointment
                : "预约失败，请稍后重试。";
    }

    @Tool(name = "取消预约挂号", value = "按患者身份和完整预约信息查询；存在则取消，不存在则提示用户核对信息。")
    @Transactional
    public String cancelAppointment(Appointment appointment) {
        String validationError = validate(appointment);
        if (validationError != null) {
            return validationError;
        }
        return appointmentService.findMatching(appointment)
                .map(found -> appointmentService.removeById(found.getId())
                        ? "取消预约成功。"
                        : "取消预约失败，请稍后重试。")
                .orElse("未找到预约记录，请核对姓名、身份证号、科室、日期和时段。");
    }

    @Tool(name = "查询是否有号源", value = "根据科室、日期、时段和可选医生姓名查询是否有号源。")
    public boolean queryDepartment(
            @P("科室名称") String department,
            @P("日期，格式 yyyy-MM-dd") String date,
            @P("时段，只能是上午或下午") String time,
            @P(value = "医生姓名", required = false) String doctorName) {
        // 当前阶段按课程文档返回 true；后续接入医生排班表后替换这里。
        return department != null && !department.isBlank()
                && isValidDate(date)
                && ("上午".equals(time) || "下午".equals(time));
    }

    private String validate(Appointment appointment) {
        if (appointment == null) {
            return "预约信息不能为空。";
        }
        if (isBlank(appointment.getUsername()) || isBlank(appointment.getIdCard())
                || isBlank(appointment.getDepartment()) || isBlank(appointment.getDate())
                || isBlank(appointment.getTime())) {
            return "请补充姓名、身份证号、预约科室、预约日期和预约时段。";
        }
        if (!appointment.getIdCard().matches("^[0-9]{17}[0-9Xx]$")) {
            return "身份证号格式不正确，应为18位。";
        }
        if (!isValidDate(appointment.getDate())) {
            return "预约日期格式不正确，应为 yyyy-MM-dd。";
        }
        if (!"上午".equals(appointment.getTime()) && !"下午".equals(appointment.getTime())) {
            return "预约时段只能是上午或下午。";
        }
        return null;
    }

    private boolean isValidDate(String date) {
        try {
            LocalDate.parse(date);
            return true;
        } catch (DateTimeParseException | NullPointerException exception) {
            return false;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
