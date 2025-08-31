import { deleteStudentUsingDelete, listStudentVoByPageUsingPost, resetPasswordUsingPut } from '@/services/course-collect-backend/studentController';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Space, Tag, Typography } from 'antd';
import React, { useRef, useState } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';
import CreateBatchModal from "./components/CreateBatchModal";
import DangerOperation from "@/components/DangerOperation";

/**
 * 学生管理页面
 *
 * @constructor
 */
const StudentAdminPage: React.FC = () => {
  // 是否显示新建窗口
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  // 是否显示批量添加学生窗口
  const [createBatchModalVisible, setCreateBatchModalVisible] = useState<boolean>(false);
  // 是否显示更新窗口
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  // 当前用户点击的数据
  const [currentRow, setCurrentRow] = useState<API.StudentVO>();

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.StudentVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteStudentUsingDelete({
        id: row.id as any,
      });
      hide();
      message.success('删除成功');
      actionRef?.current?.reload();
      return true;
    } catch (error: any) {
      hide();
      message.error('删除失败，' + error.message);
      return false;
    }
  };

  /**
   * 重置密码
   *
   * @param row
   */
    const handleReset = async (row: API.StudentVO) => {
      const hide = message.loading('正在重置');
      if (!row) return true;
      try {
        await resetPasswordUsingPut({
          id: row.id as any,
        });
        hide();
        message.success('重置成功');
        actionRef?.current?.reload();
        return true;
      } catch (error: any) {
        hide();
        message.error('重置失败，' + error.message);
        return false;
      }
    };

  /**
   * 表格列配置
   */
  const columns: ProColumns<API.StudentVO>[] = [
    {
      title: '学号',
      dataIndex: 'stuNumber',
      valueType: 'text',
    },
    {
      title: '姓名',
      dataIndex: 'stuName',
      valueType: 'text',
    },
    {
      title: '头像',
      dataIndex: 'avatarUrl',
      valueType: 'image',
      fieldProps: {
        width: 32,
      },
      hideInForm: true,
      hideInSearch: true,
    },
    {
      title: '权限',
      dataIndex: 'stuRole',
      hideInForm: true,
      valueEnum: {
        admin: { text: '管理员'},
        stu: { text: '学生'},
      },
      render: (_, record) => {
        const color = record.stuRole === 'admin' ? 'red' : 'green';
        const text = record.stuRole === 'admin' ? '管理员' : '学生';
        return <Tag color={color}>{text}</Tag>;
      }
    },
    {
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      render: (_, record) => (
        <Space size="middle">
          <Typography.Link
            onClick={() => {
              setCurrentRow(record);
              setUpdateModalVisible(true);
            }}
          >
            修改
          </Typography.Link>
          <DangerOperation
            text={'重置密码'}
            onConfirm={() => handleReset(record)}
          />
          <DangerOperation
            text={'删除'}
            onConfirm={() => handleDelete(record)}
          />
        </Space>
      ),
    },
  ];
  return (
    <PageContainer>
      <ProTable<API.StudentVO>
        headerTitle={false}
        actionRef={actionRef}
        rowKey="key"
        search={{
          labelWidth: 120,
        }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateModalVisible(true);
            }}
          >
            <PlusOutlined /> 新建
          </Button>,
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateBatchModalVisible(true);
            }}
          >
            <PlusOutlined /> 批量添加学生
          </Button>,
        ]}
        request={async (params, sort, filter) => {
          const sortField = Object.keys(sort)?.[0];
          const sortOrder = sort?.[sortField] ?? undefined;
          const { data, code } = await listStudentVoByPageUsingPost({
            ...params,
            sortField,
            sortOrder,
            ...filter,
          } as API.StudentQueryRequest);

          return {
            success: code === 0,
            data: data?.records || [],
            total: Number(data?.total) || 0,
          };
        }}
        columns={columns}
      />
      <CreateModal
        visible={createModalVisible}
        columns={columns}
        onSubmit={() => {
          setCreateModalVisible(false);
          actionRef.current?.reload();
        }}
        onCancel={() => {
          setCreateModalVisible(false);
        }}
      />
      <CreateBatchModal
        visible={createBatchModalVisible}
        onSubmit={() => {
          setCreateBatchModalVisible(false);
          actionRef.current?.reload();
        }}
        onCancel={() => {
          setCreateBatchModalVisible(false);
        }}
      />
      <UpdateModal
        visible={updateModalVisible}
        columns={columns}
        oldData={currentRow}
        onSubmit={() => {
          setUpdateModalVisible(false);
          setCurrentRow(undefined);
          actionRef.current?.reload();
        }}
        onCancel={() => {
          setUpdateModalVisible(false);
        }}
      />
    </PageContainer>
  );
};
export default StudentAdminPage;
