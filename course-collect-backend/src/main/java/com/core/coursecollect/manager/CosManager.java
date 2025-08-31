package com.core.coursecollect.manager;

import com.core.coursecollect.common.ErrorCode;
import com.core.coursecollect.config.CosClientConfig;
import com.core.coursecollect.exception.BusinessException;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.exception.CosClientException;
import com.qcloud.cos.exception.CosServiceException;
import com.qcloud.cos.model.*;
import com.qcloud.cos.model.ciModel.common.MediaOutputObject;
import com.qcloud.cos.model.ciModel.job.FileCompressConfig;
import com.qcloud.cos.model.ciModel.job.FileProcessJobResponse;
import com.qcloud.cos.model.ciModel.job.FileProcessJobType;
import com.qcloud.cos.model.ciModel.job.FileProcessRequest;
import com.qcloud.cos.transfer.TransferManager;
import com.qcloud.cos.transfer.Upload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.Date;

/**
 * COS 对象存储操作
 *
 */
@Component
@Slf4j
public class CosManager {

    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private COSClient cosClient;

    @Resource
    private TransferManager tm;

    /**
     * 上传对象 失败抛出异常
     *
     *
     * @param key
     * @param file
     * @return
     */
    public void putObject(String key, File file) {
        // 1.构建请求
        PutObjectRequest req = new PutObjectRequest(cosClientConfig.getBucket(), key, file);
        try {
            // 2.调用接口 得到异步结果Upload
            Upload upload = tm.upload(req);
            // 3.等待上传完成
            UploadResult result = upload.waitForUploadResult(); // 阻塞到完成
        } catch (CosServiceException e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传失败");
        } catch (CosClientException e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "文件上传失败");
        } catch (InterruptedException e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传被中断");
        }
    }

    /**
     * 获取对象
     *
     * @param key 唯一键
     * @return
     */
    public COSObject getObject(String key) {
        GetObjectRequest getObjectRequest = new GetObjectRequest(cosClientConfig.getBucket(), key);
        return cosClient.getObject(getObjectRequest);
    }

    /**
     * 列出对象
     *
     * @param key
     * @return
     */
    public ObjectListing listObjects(String key) {
        ListObjectsRequest listObjectsRequest = new ListObjectsRequest();
        listObjectsRequest.setBucketName(cosClientConfig.getBucket());
        listObjectsRequest.setPrefix(key);
        return cosClient.listObjects(listObjectsRequest);
    }

    /**
     * 重命名对象
     *
     * @param oldKey
     * @param newKey
     */
    public void renameObject(String oldKey, String newKey) {
        CopyObjectRequest copyObjectRequest = new CopyObjectRequest(cosClientConfig.getBucket(), oldKey,
                cosClientConfig.getBucket(), newKey);
        cosClient.copyObject(copyObjectRequest);
        DeleteObjectRequest deleteObjectRequest = new DeleteObjectRequest(cosClientConfig.getBucket(), oldKey);
        cosClient.deleteObject(deleteObjectRequest);
    }

    /**
     * 删除对象
     *
     * @param key
     */
    public void deleteObject(String key) {
        DeleteObjectRequest deleteObjectRequest = new DeleteObjectRequest(cosClientConfig.getBucket(), key);
        cosClient.deleteObject(deleteObjectRequest);
    }

    /**
     * 生成临时下载链接
     *
     * @param key
     * @return
     */
    public String generatePresignedUrl(String key) {
        // 过期时间60秒
        Date expiration = new Date(System.currentTimeMillis() + 60 * 1000);
        GeneratePresignedUrlRequest generatePresignedUrlRequest = new GeneratePresignedUrlRequest(cosClientConfig.getBucket(), key);
        return cosClient.generatePresignedUrl(cosClientConfig.getBucket(), key, expiration).toString();
    }



    /**
     * 压缩目录(zip格式)
     * 使用数据万象 已废弃，堪比老奶奶过马路
     *
     * @param key ep: source/
     * @param outputPath ep: output/test.zip
     * @return
     */
    public void fileCompressAndWait(String key, String outputPath) throws InterruptedException {
        // 1.创建提交任务请求对象
        FileProcessRequest submitRequest = new FileProcessRequest();
        // 2.添加请求参数
        // https://cloud.tencent.com/document/product/436/83112
        submitRequest.setBucketName(cosClientConfig.getBucket());
        submitRequest.setTag(FileProcessJobType.FileCompress);
        FileCompressConfig fileCompressConfig = submitRequest.getOperation().getFileCompressConfig();
        fileCompressConfig.setFormat("zip");
        fileCompressConfig.setFlatten("0");
        fileCompressConfig.setPrefix(key);
        fileCompressConfig.setType("faster");
        submitRequest.setQueueId(cosClientConfig.getQueueId());
        MediaOutputObject output = submitRequest.getOperation().getOutput();
        output.setBucket(cosClientConfig.getBucket());
        output.setRegion(cosClientConfig.getRegion());
        output.setObject(outputPath);
        // 3.调用接口,获取任务响应对象
        FileProcessJobResponse response = cosClient.createFileProcessJob(submitRequest);
        // 4.等待压缩完成
        String jobId = response.getJobDetail().getJobId();
        FileProcessRequest queryRequest = new FileProcessRequest();
        queryRequest.setBucketName(cosClientConfig.getBucket());
        queryRequest.setJobId(jobId);
        String state;
        int i = 0;
        do {
            i++;
            Thread.sleep(2000);
            FileProcessJobResponse queryResp = cosClient.describeFileProcessJob(queryRequest);
            log.info("查询压缩任务 {} {}次", key, i);
            state = queryResp.getJobDetail().getState();
            if ("Failed".equals(state)) {
                log.error("文件压缩失败{}", queryResp.getJobDetail());
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "压缩失败");
            }
        } while (!"Success".equals(state));
    }

}