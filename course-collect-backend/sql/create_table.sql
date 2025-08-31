# 数据库初始化

-- 创建库
create database if not exists course_collect;

-- 切换库
use course_collect;

-- student 记录学生信息
create table if not exists student
(
    id           bigint auto_increment comment 'id' primary key,
    stuNumber  varchar(256)                unique      not null comment '学号（账号）',
    stuPassword varchar(512)  default '0be190adeb335ec3b7d8c983b13c2b83'         not null comment '密码',
    stuName     varchar(256)  default '无名' null comment '学生姓名',
    avatarUrl   varchar(1024) default 'https://gw.alipayobjects.com/zos/antfincdn/XAosXuNZyF/BiazfanxmamNRoxxVxka.png' null comment '头像链接',
    stuRole     varchar(256)  default 'stu'            not null comment '角色：stu/admin',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间'
) comment '学生信息' collate = utf8mb4_unicode_ci;

-- class_info 记录班级信息 （总人数：方便统计未交人数占比）
create table if not exists class_info
(
    id           bigint auto_increment comment 'id' primary key,
    className    varchar(256)                           not null comment '班级名称',
    totalNum     int          default 0                 not null comment '班级总人数',
    stuId        bigint                                not null comment '创建人id',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_stuId (stuId)
) comment '班级信息' collate = utf8mb4_unicode_ci;

-- course_info 记录发布的作业信息 （关联班级）
create table if not exists course_info
(
    id           bigint auto_increment comment 'id' primary key,
    stuId        bigint                                not null comment '发布人id',
    classId      bigint                                not null comment '班级id',
    courseName   varchar(256)                          not null comment '作业名称',
    courseDesc   varchar(1024)   default '无'           null comment '作业描述',
    courseType   varchar(256)                          not null comment '作业类型 .zip/.doc等',
    courseStatus varchar(256) default 'collecting'     not null comment '作业状态：collecting收集中/expired已截止',
    namingFormat varchar(256)                          not null comment '命名格式：{stuId},{stuName},{stuNumber}等等',
    submittedNum varchar(256) default '0'              not null comment '已提交人数',
    expireTime   datetime                              not null comment '截止时间',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_stuId (stuId),
    index idx_classId (classId),
    index ids_expireTime (expireTime)
) comment '作业信息' collate = utf8mb4_unicode_ci;

-- submission 学生作业提交情况表 （关联学生和作业）
create table if not exists submission
(
    id           bigint auto_increment comment 'id' primary key,
    stuId        bigint                                not null comment '学生id',
    courseId     bigint                                not null comment '作业id',
    submitStatus tinyint      unsigned    default  0   not null comment '提交状态：0未提交/1已提交',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '第一次提交时间',
    submitTime   datetime                                        on update CURRENT_TIMESTAMP comment '最后一次提交时间',
    isDelete     tinyint      default 0                 not null comment '是否删除',
    index idx_stuId (stuId),
    index idx_courseId (courseId)
) comment '学生作业提交情况' collate = utf8mb4_unicode_ci;

-- student_class 学生和班级映射表
create table if not exists student_class
(
    id           bigint auto_increment comment 'id' primary key,
    stuId        bigint                                not null comment '学生id',
    classId      bigint                                not null comment '班级id',
    createTime   datetime     default CURRENT_TIMESTAMP not null comment '创建时间',
    updateTime   datetime     default CURRENT_TIMESTAMP not null on update CURRENT_TIMESTAMP comment '更新时间',
    index idx_stuId (stuId),
    index idx_classId (classId),
    constraint uk_stuId_classId unique (classId, stuId)
) comment '学生和班级映射表' collate = utf8mb4_unicode_ci;