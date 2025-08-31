package com.core.coursecollect.mapper;

import com.core.coursecollect.model.entity.StudentClass;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 86195
* @description 针对表【student_class(学生和班级映射表)】的数据库操作Mapper
* @createDate 2024-10-08 21:14:13
* @Entity com.core.coursecollect.model.entity.StudentClass
*/
public interface StudentClassMapper extends BaseMapper<StudentClass> {

    /**
     * 批量插入或更新 如果插入数据与数据库重复则跳过
     *
     * @param studentClassList 学生班级关联列表
     * @return 插入成功的行数
     */
    @Insert("<script>" +
            "insert ignore into student_class (stuId, classId) values " +
            "<foreach collection='studentClassList' item='item' index='index' separator=','>" +
            "(#{item.stuId}, #{item.classId})" +
            "</foreach>" +
            "</script>")
    int insertBatchIgnoreDuplicate(@Param("studentClassList") List<StudentClass> studentClassList);

}




