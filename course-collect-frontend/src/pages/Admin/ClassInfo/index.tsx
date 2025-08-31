import ClassDetail from '@/components/ClassDetail';
import CreateModal from '@/pages/Admin/ClassInfo/components/CreateModal';
import UpdateModal from '@/pages/Admin/ClassInfo/components/UpdateModal';
import { deleteClassInfoUsingDelete, listClassInfoVoByPageUsingPost } from '@/services/course-collect-backend/classInfoController';
import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Modal, Popconfirm, Space, Typography } from 'antd';
import React, { useRef, useState } from 'react';
import DangerOperation from "@/components/DangerOperation";

/**
 * 班级信息管理页面
 *
 * @constructor
 */
const ClassInfoAdminPage: React.FC = () => {
  // 是否显示新建窗口
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  // 是否显示更新窗口
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  // 是否显示详情窗口
  const [detailModalVisible, setDetailModalVisible] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  // 当前用户点击的数据
  const [currentRow, setCurrentRow] = useState<API.ClassInfoVO>();

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.ClassInfoVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteClassInfoUsingDelete({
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
   * 表格列配置
   */
  const columns: ProColumns<API.ClassInfoVO>[] = [
    {
      title: '班级名',
      dataIndex: 'className',
      valueType: 'text',
    },
    {
      title: '班级总人数',
      dataIndex: 'totalNum',
      valueType: 'text',
      hideInSearch: true,
      hideInForm: true,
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
              setDetailModalVisible(true);
            }}
          >
            查看详情
          </Typography.Link>
          <Typography.Link
            onClick={() => {
              setCurrentRow(record);
              setUpdateModalVisible(true);
            }}
          >
            修改
          </Typography.Link>
          <DangerOperation
            onConfirm={() => handleDelete(record)}
            text="删除"
          />
        </Space>
      ),
    },
  ];
  return (
    <PageContainer>
      <ProTable<API.ClassInfoVO>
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
        ]}
        request={async (params, sort, filter) => {
          const sortField = Object.keys(sort)?.[0];
          const sortOrder = sort?.[sortField] ?? undefined;

          const { data, code } = await listClassInfoVoByPageUsingPost({
            ...params,
            sortField,
            sortOrder,
            ...filter,
          } as API.ClassInfoQueryRequest);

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
      <Modal
        destroyOnClose
        title={currentRow?.className}
        open={detailModalVisible}
        footer={null}
        onCancel={() => {
          setDetailModalVisible(false);
        }}
        width={1200}
      >
        <ClassDetail 
          classId={currentRow?.id || -1}
        />
      </Modal>
    </PageContainer>
  );
};
export default ClassInfoAdminPage;
