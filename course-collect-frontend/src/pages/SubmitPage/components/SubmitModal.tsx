import { uploadFileUsingPost } from '@/services/course-collect-backend/fileController';
import { ProForm, ProFormUploadDragger } from '@ant-design/pro-components';
import '@umijs/max';
import { message, Modal, Progress } from 'antd';
import { UploadFile } from 'antd/lib';
import React, { useState } from 'react';

interface Props {
  visible: boolean;
  onSubmit: () => void;
  onCancel: () => void;
  courseId: number;
  courseType: string;
  maxFileSize: number;
}

/**
 * 创建弹窗
 * @param props
 * @constructor
 */
const SubmitModal: React.FC<Props> = (props) => {
  const { visible, onSubmit, onCancel, courseId, courseType, maxFileSize } = props;
  const [uploadProgress, setUploadProgress] = useState(0);
  const [uploadStatus, setUploadStatus] = useState<'active' | 'success' | 'exception' | 'normal' | 'active' | undefined>('active');

  /**
   * 提交文件
   * @param courseId
   * @param file
  */
  const handleSubmit = async (courseId: number, file: File) => {
    const hide = message.loading('正在上传');
    try {
      hide();
      const res = await uploadFileUsingPost({ courseId }, {}, file, {}, (percent: number) => { setUploadProgress(percent) });
      message.success(`提交成功`);
      return true;
    } catch (error: any) {
      hide();
      setUploadStatus('exception');
      message.error('提交失败, ' + error.message);
      return false;
    }
  };

  return (
    <Modal
      destroyOnClose
      title={'提交文件'}
      open={visible}
      footer={null}
      onCancel={() => {
        onCancel?.();
        // 重置进度
        setUploadProgress(0);
      }}
    >
      <ProForm
        onFinish={async (values) => {
          // 重置进度
          setUploadProgress(0);
          setUploadStatus('active');
          const file = values.file[0].originFileObj
          const success = await handleSubmit(courseId, file);
          if (success) {
            onSubmit?.();
            // 重置进度
            setUploadProgress(0);
          }
        }}
      >
        <ProFormUploadDragger
          name={'file'}
          label={`选择文件(小于 ${maxFileSize} MB)`}
          description={null}
          fieldProps={{
            beforeUpload: (file: File) => {
              const oneM = 1024 * 1024;
              if (file.size > maxFileSize * oneM) {
                message.error(`文件大小超过 ${maxFileSize} MB, 服务器机魂大怒, 请删除非必要文件如 build 文件夹, 有效减少上传时间`, 10);
              }
              return false;
            },
            accept: courseType,
            maxCount: 1,
          }}
        />
        {uploadProgress > 0 && (
          <Progress percent={uploadProgress} size={'small'} status={uploadStatus} />
        )}
      </ProForm>
    </Modal>
  );
};
export default SubmitModal;
