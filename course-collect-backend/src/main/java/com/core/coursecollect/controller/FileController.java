package com.core.coursecollect.controller;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.core.coursecollect.annotation.AuthCheck;
import com.core.coursecollect.common.BaseResponse;
import com.core.coursecollect.common.CommonUtils;
import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.common.ResultUtils;
import com.core.coursecollect.constant.CourseConstant;
import com.core.coursecollect.constant.FileConstant;
import com.core.coursecollect.constant.SubmissionConstant;
import com.core.coursecollect.constant.UserConstant;
import com.core.coursecollect.exception.BusinessException;
import com.core.coursecollect.manager.CosManager;
import com.core.coursecollect.model.entity.CourseInfo;
import com.core.coursecollect.model.entity.Student;
import com.core.coursecollect.model.entity.Submission;
import com.core.coursecollect.service.CourseInfoService;
import com.core.coursecollect.service.SettingService;
import com.core.coursecollect.service.StudentService;
import com.core.coursecollect.service.SubmissionService;
import com.qcloud.cos.model.COSObjectInputStream;
import com.qcloud.cos.model.COSObjectSummary;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.ciModel.job.FileCompressResult;
import com.qcloud.cos.model.ciModel.job.FileProcessJobResponse;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.CompressionMethod;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 文件接口
 * 文件夹命名为courseName-courseId
 *
 */
@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {

    @Resource
    private StudentService studentService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private SubmissionService submissionService;

    @Resource
    private SettingService settingService;

    @Resource
    private CosManager cosManager;

    private final ExecutorService executorService = new ThreadPoolExecutor(
            16,
            32,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1024),
            new ThreadPoolExecutor.AbortPolicy()
    );

    /**
     * 下载文件
     *
     * @param courseId
     * @return
     */
    @GetMapping("/download/{courseId}")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> downloadZipFile(@PathVariable Long courseId, HttpServletRequest request) throws IOException, ExecutionException, InterruptedException {
        long current = System.currentTimeMillis();
        // 1.校验
        if (courseId == null || courseId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 2.详细信息
        CourseInfo courseInfo = courseInfoService.getById(courseId);
        if (courseInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        // 3.获取对象列表，并发下载
        Path tempDir = Files.createTempDirectory("cos-download-");
        String folderName = String.format("%s-%s", courseInfo.getCourseName(), courseId);
        String prefix = folderName + "/";

        List<COSObjectSummary> fileList = cosManager.listObjects(prefix).getObjectSummaries();

        long totalDownloadTime = System.currentTimeMillis();
        Path downloadDir = tempDir.resolve(folderName);
        Files.createDirectory(downloadDir);

        ArrayList<CompletableFuture<Void>> futures = new ArrayList<>();
        for (COSObjectSummary summary : fileList) {
            futures.add(CompletableFuture.runAsync(() -> {
                String key = summary.getKey();
                Path localFilePath = tempDir.resolve(key);
                try (COSObjectInputStream cosIn = cosManager.getObject(key).getObjectContent();
                     OutputStream out = Files.newOutputStream(localFilePath)) {
                    IOUtils.copy(cosIn, out);
                } catch (IOException e) {
                    log.error("从 COS 文件拉取 {} 失败", key);
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "生成链接时拉取文件失败");
                }
            }, executorService));
        }
        // 4.等待所有下载完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        log.info("总下载时间为 {} ms", CommonUtils.diff(totalDownloadTime));

        // 5.压缩
        long compressTime = System.currentTimeMillis();
        String zipFileName = String.format("%s.zip", folderName);
        Path zipFilePath = tempDir.resolve(zipFileName);
        ZipParameters parameters = new ZipParameters();
        // 收集的已经是压缩文件了，设置只打包，顷刻炼化
        parameters.setCompressionMethod(CompressionMethod.STORE);
        parameters.setCompressionLevel(CompressionLevel.FAST);
        try (ZipFile zipFile = new ZipFile(zipFilePath.toFile())) {
            zipFile.addFolder(downloadDir.toFile(), parameters);
            log.info("压缩文件 {} 耗时 {} ms", prefix, CommonUtils.diff(compressTime));
            // 6.上传到COS
            long uploadTime = System.currentTimeMillis();
            String zipKey = String.format("course-collect-zip/%s", zipFileName);
            cosManager.putObject(zipKey, zipFile.getFile());
            log.info("上传文件 {} 耗时 {} 秒", zipFileName, CommonUtils.diff(uploadTime));
        } finally {
            // 清理临时文件
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
        // 7.获取临时下载链接
        String presignedUrl = cosManager.generatePresignedUrl(String.format("course-collect-zip/%s", zipFileName));
        // 8.记录
        Student student = studentService.getLoginStudent(request);
        log.info("id:{} number:{} name:{} 下载 {} 生成链接总耗时 {} ms", student.getId(), student.getStuNumber(), student.getStuName(), zipFileName, CommonUtils.diff(current));
        return ResultUtils.success(presignedUrl);
    }

    /**
     * 上传文件
     *
     * @param multipartFile
     * @param request
     * @return
     */
    @PostMapping("/upload/{courseId}")
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<String> uploadFile(@RequestPart("file") MultipartFile multipartFile,
                                           @PathVariable Long courseId, HttpServletRequest request) throws IOException {
        // 1.校验
        if (multipartFile == null || courseId == null || courseId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        // 2.获取当前登录学生信息和作业信息
        Student loginStudent = studentService.getLoginStudent(request);
        CourseInfo courseInfo = courseInfoService.getById(courseId);
        if (courseInfo == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        if (!courseInfo.getCourseStatus().equals(CourseConstant.COLLECTING)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "收集已截止");
        }
        // 3.填充命名格式中占位符
        String namingFormat = courseInfo.getNamingFormat();
        String suffix = FileUtil.getSuffix(multipartFile.getOriginalFilename());
        String fileName = String.format("%s.%s",
                courseInfoService.convertNamingFormat(namingFormat, loginStudent), suffix);
        // 4.校验文件
        validFile(multipartFile, courseInfo.getCourseType());
        String key = String.format("/%s-%s/%s", courseInfo.getCourseName(), courseId, fileName);

        Path temp = null;
        try {
            // 5.上传文件
            long current = System.currentTimeMillis();
            temp = Files.createTempFile("cos-", ".tmp");
            multipartFile.transferTo(temp);
            cosManager.putObject(key, temp.toFile());
            log.info("id:{} number:{} name:{} 上传 {} 耗时 {} ms",
                    loginStudent.getId(),
                    loginStudent.getStuNumber(),
                    loginStudent.getStuName(),
                    multipartFile.getOriginalFilename(), CommonUtils.diff(current));
            // 6.保存提交记录
            QueryWrapper<Submission> queryWrapper = new QueryWrapper<Submission>()
                    .eq("stuId", loginStudent.getId())
                    .eq("courseId", courseId);
            Submission oldSubmission = submissionService.getOne(queryWrapper);
            Submission submission = new Submission();
            submission.setStuId(loginStudent.getId());
            submission.setCourseId(courseId);
            submission.setSubmitStatus(SubmissionConstant.SUBMITTED);
            submission.setSubmitTime(new DateTime());
            if (oldSubmission == null) {
                submissionService.save(submission);
                // 作业提交数+1
                courseInfoService.increaseSubmittedNum(courseInfo);
            } else {
                submission.setId(oldSubmission.getId());
                submissionService.updateById(submission);
                if (oldSubmission.getSubmitStatus().equals(SubmissionConstant.NOT_SUBMITTED)) {
                    // 作业提交数+1
                    courseInfoService.increaseSubmittedNum(courseInfo);
                }
            }
            // 7.返回可访问地址
            return ResultUtils.success(FileConstant.COS_HOST + key);
        } finally {
            // 删除临时文件
            if (temp != null)
                Files.deleteIfExists(temp);
        }
    }

    /**
     * 校验文件
     *
     * @param multipartFile
     * @param courseType
     */
    private void validFile(MultipartFile multipartFile, String courseType) {
        // 1.获取文件大小和后缀
        long fileSize = multipartFile.getSize();
        String fileSuffix = "." + FileUtil.getSuffix(multipartFile.getOriginalFilename());
        final long ONE_M = 1024 * 1024L;
        // 2.获取文件大小上限
        Integer maxFileSize = settingService.getMaxFileSize();
        if (maxFileSize == null)
            maxFileSize = FileConstant.DEFAULT_LIMIT;
        if (fileSize > ONE_M * maxFileSize) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("文件大小不能超过 %s MB", maxFileSize));
        }
        // 3.判断文件类型是否正确
        String[] types = courseType.split(", ");
        for (String type : types) {
            if (fileSuffix.equals(type)) {
                return;
            }
        }
        throw new BusinessException(ErrorCode.PARAMS_ERROR, String.format("文件类型错误, 支持的类型: %s", courseType));
    }

}
