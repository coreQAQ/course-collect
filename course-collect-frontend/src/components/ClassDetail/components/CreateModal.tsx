import {ProColumns, ProTable} from '@ant-design/pro-components';
import '@umijs/max';
import {message, Modal} from 'antd';
import React from 'react';
import {addStudentToClassUsingPost} from "@/services/course-collect-backend/classInfoController";

interface Props {
  visible: boolean;
  columns: ProColumns<API.ClassInfoVO>[];
  onSubmit: () => void;
  onCancel: () => void;
  classId: number;
}

/**
 * 添加节点
 * @param fields
 */
const handleAdd = async (fields: API.StudentClassAddRequest) => {
  const hide = message.loading('正在添加');
  try {
    await addStudentToClassUsingPost(fields);
    hide();
    message.success('添加成功');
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
const CreateModal: React.FC<Props> = (props) => {
  const { visible, columns, onSubmit, onCancel, classId } = props;

  return (
    <Modal
      destroyOnClose
      title={'添加学生'}
      open={visible}
      footer={null}
      onCancel={() => {
        onCancel?.();
      }}
    >
      <ProTable
        type="form"
        columns={columns}
        onSubmit={async (values: API.StudentClassAddRequest) => {
          values.classId = classId;
          const success = await handleAdd(values);
          if (success) {
            onSubmit?.();
          }
        }}
      />
    </Modal>
  );
};
export default CreateModal;
