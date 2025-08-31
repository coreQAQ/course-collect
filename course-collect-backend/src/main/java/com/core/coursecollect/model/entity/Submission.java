package com.core.coursecollect.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 学生作业提交情况
 * @TableName submission
 */
@TableName(value ="submission")
@Data
public class Submission implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 学生id
     */
    private Long stuId;

    /**
     * 作业id
     */
    private Long courseId;

    /**
     * 提交状态：0未提交/1已提交
     */
    private Integer submitStatus;

    /**
     * 第一次提交时间
     */
    private Date createTime;

    /**
     * 最后一次提交时间
     */
    private Date submitTime;

    /**
     * 是否删除
     */
    private Integer isDelete;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}