import {ProForm, ProFormUploadDragger} from '@ant-design/pro-components';
import '@umijs/max';
import {message, Modal} from 'antd';
import React from 'react';
import {addStudentToClassBatchUsingPost} from "@/services/course-collect-backend/classInfoController";

interface Props {
  visible: boolean;
  onSubmit: () => void;
  onCancel: () => void;
  classId: number;
}

/**
 * 批量添加节点
 * @param classId
 * @param file
 */
const handleAddBatch = async (classId: number, file: File) => {
  const hide = message.loading('正在添加');
  try {
    const res = await addStudentToClassBatchUsingPost({ classId }, {}, file);
    hide();
    message.success(`添加成功，共添加${res.data}个学生`);
    return true;
  } catch (error: any) {
    hide();
    message.error('添加失败，' + error.message);
    return false;
  }
};

/**
 * 创建弹窗
 * @param props
 * @constructor
 */
const CreateBatchModal: React.FC<Props> = (props) => {
  const { visible, onSubmit, onCancel, classId } = props;

  return (
    <Modal
      destroyOnClose
      title={'批量添加学生到班级'}
      open={visible}
      footer={null}
      onCancel={() => {
        onCancel?.();
      }}
    >
      <ProForm
        onFinish={async (values) => {
          const file = values.file[0].originFileObj
          const success = await handleAddBatch(classId, file);
          if (success) {
            onSubmit?.();
          }
        }}
      >
        <ProFormUploadDragger
          name={'file'}
          label={'选择文件'}
          fieldProps={{
            beforeUpload: () => false,
            accept: '.xlsx, .xls',
            maxCount: 1,
          }}
        />
      </ProForm>
    </Modal>
  );
};
export default CreateBatchModal;
