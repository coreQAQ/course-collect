package com.core.coursecollect.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 作业信息
 * @TableName course_info
 */
@TableName(value ="course_info")
@Data
public class CourseInfo implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 发布人id
     */
    private Long stuId;

    /**
     * 班级id
     */
    private Long classId;

    /**
     * 作业名称（磁盘文件夹名称）
     */
    private String courseName;

    /**
     * 作业描述
     */
    private String courseDesc;

    /**
     * 作业类型 .zip/.doc等
     */
    private String courseType;

    /**
     * 作业状态：collecting收集中/expired已截止
     */
    private String courseStatus;

    /**
     * 学生提交的作业命名格式如:{stuNumber},{stuName}等等
     */
    private String namingFormat;

    /**
     * 已提交人数
     */
    private Integer submittedNum;

    /**
     * 截止时间
     */
    private Date expireTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}