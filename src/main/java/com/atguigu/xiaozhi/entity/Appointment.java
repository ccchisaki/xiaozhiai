package com.atguigu.xiaozhi.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import dev.langchain4j.model.output.structured.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("appointment")
public class Appointment {

    @TableId(type = IdType.AUTO)
    private Long id;

    @Description("患者姓名，必填")
    private String username;

    @Description("身份证号，必填，18位")
    private String idCard;

    @Description("预约科室，必填")
    private String department;

    @Description("预约日期，必填，格式 yyyy-MM-dd")
    private String date;

    @Description("预约时段，必填，只能是上午或下午")
    private String time;

    @Description("医生姓名，可选")
    private String doctorName;
}
