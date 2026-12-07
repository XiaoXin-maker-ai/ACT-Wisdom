package com.itbaizhan.farm_plant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 任务参与雇员实体类。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("plant_task_employee")
public class TaskEmployee {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long taskId;

    private Long employeeId;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
