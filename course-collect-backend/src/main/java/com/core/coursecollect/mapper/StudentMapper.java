package com.core.coursecollect.mapper;

import com.core.coursecollect.model.entity.Student;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86195
* @description 针对表【student(学生信息)】的数据库操作Mapper
* @createDate 2024-10-04 17:00:14
* @Entity com.core.coursecollect.model.entity.Student
*/
public interface StudentMapper extends BaseMapper<Student> {

    /**
     * 批量插入或更新 如果插入数据与数据库重复则跳过
     *
     * @param studentList 学生班级关联列表
     * @return 插入成功的行数
     */
    @Insert("<script>" +
            "insert ignore into student (stuNumber, stuName, stuPassword) values " +
            "<foreach collection='studentList' item='item' index='index' separator=','>" +
            "(#{item.stuNumber}, #{item.stuName}, #{item.stuPassword})" +
            "</foreach>" +
            "</script>")
    int insertBatchIgnoreDuplicate(@Param("studentList") List<Student> studentList);

}