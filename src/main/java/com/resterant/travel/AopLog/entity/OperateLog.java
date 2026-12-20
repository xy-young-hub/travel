package com.resterant.travel.AopLog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志表 实体类
 */
@TableName("operate_log")
public class OperateLog {

    // ID
    @TableId(type = IdType.AUTO)
    private Integer id;

    // 操作人ID
    private Integer operateEmpId;

    // 操作时间
    private LocalDateTime operateTime;

    // 操作的类名
    private String className;

    // 操作的方法名
    private String methodName;

    // 方法参数
    private String methodParams;

    // 返回值
    private String returnValue;

    // 方法执行耗时，单位:ms
    private Long costTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOperateEmpId() { return operateEmpId; }
    public void setOperateEmpId(Integer operateEmpId) { this.operateEmpId = operateEmpId; }
    public LocalDateTime getOperateTime() { return operateTime; }
    public void setOperateTime(LocalDateTime operateTime) { this.operateTime = operateTime; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }
    public String getMethodParams() { return methodParams; }
    public void setMethodParams(String methodParams) { this.methodParams = methodParams; }
    public String getReturnValue() { return returnValue; }
    public void setReturnValue(String returnValue) { this.returnValue = returnValue; }
    public Long getCostTime() { return costTime; }
    public void setCostTime(Long costTime) { this.costTime = costTime; }
}