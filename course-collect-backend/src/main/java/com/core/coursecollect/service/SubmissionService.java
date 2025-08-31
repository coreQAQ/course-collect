package com.core.coursecollect.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.core.coursecollect.model.dto.submission.SubmissionQueryRequest;
import com.core.coursecollect.model.entity.Submission;

/**
* @author 86195
* @description 针对表【submission(学生作业提交情况)】的数据库操作Service
* @createDate 2024-10-08 21:18:49
*/
public interface SubmissionService extends IService<Submission> {

    /**
     * 校验
     *
     * @param submission
     * @param add
     */
    void validSubmission(Submission submission, boolean add);

    /**
     * 获取查询条件
     *
     * @param submissionQueryRequest
     * @return
     */
    QueryWrapper<Submission> getQueryWrapper(SubmissionQueryRequest submissionQueryRequest);

//    /**
//     * 获取作业信息封装
//     *
//     * @param submission
//     * @return
//     */
//    SubmissionVO getSubmissionVO(Submission submission);
//
//    /**
//     * 分页获取作业信息封装
//     *
//     * @param submissionPage
//     * @return
//     */
//    Page<SubmissionVO> getSubmissionVOPage(Page<Submission> submissionPage);

}
