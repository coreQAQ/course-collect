package com.core.coursecollect.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.constant.SubmissionConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.model.dto.submission.SubmissionQueryRequest;
import com.core.coursecollect.model.entity.Submission;
import com.core.coursecollect.service.SubmissionService;
import com.core.coursecollect.mapper.SubmissionMapper;
import org.springframework.stereotype.Service;

/**
* @author 86195
* @description 针对表【submission(学生作业提交情况)】的数据库操作Service实现
* @createDate 2024-10-08 21:18:49
*/
@Service
public class SubmissionServiceImpl extends ServiceImpl<SubmissionMapper, Submission>
    implements SubmissionService{


    @Override
    public void validSubmission(Submission submission, boolean add) {
        if (submission == null){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long stuId = submission.getStuId();
        Long courseId = submission.getCourseId();
        Integer submitStatus = submission.getSubmitStatus();
        if (add){
            if (stuId == null || courseId == null || submitStatus == null){
                throw new BusinessException(ErrorCode.PARAMS_ERROR);
            }
        }
        if (stuId != null && stuId <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if (courseId != null && courseId <= 0){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        if (submitStatus != null && (!submitStatus.equals(SubmissionConstant.SUBMITTED) || !submitStatus.equals(SubmissionConstant.NOT_SUBMITTED))){
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
    }

    @Override
    public QueryWrapper<Submission> getQueryWrapper(SubmissionQueryRequest submissionQueryRequest) {
        return null;
    }
}




