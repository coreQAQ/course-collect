import { PlusOutlined } from '@ant-design/icons';
import type { ActionType, ProColumns } from '@ant-design/pro-components';
import { PageContainer, ProTable } from '@ant-design/pro-components';
import '@umijs/max';
import { Button, message, Space, Typography } from 'antd';
import React, { useRef, useState } from 'react';
import CreateModal from './components/CreateModal';
import UpdateModal from './components/UpdateModal';
import {
  deleteCourseInfoUsingDelete,
  listCourseInfoVoByPageUsingPost
} from '@/services/course-collect-backend/courseInfoController';
import DangerOperation from "@/components/DangerOperation";
import { listStudentCreatedClassUsingGet } from "@/services/course-collect-backend/classInfoController";
import { downloadZipFileUsingGet } from '@/services/course-collect-backend/fileController';
import { exportSubmissionUsingGet } from '@/services/course-collect-backend/submissionController';

/**
 * 作业信息管理页面
 *
 * @constructor
 */
const CourseInfoAdminPage: React.FC = () => {
  // 是否显示新建窗口
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  // 是否显示更新窗口
  const [updateModalVisible, setUpdateModalVisible] = useState<boolean>(false);
  const actionRef = useRef<ActionType>();
  // 当前用户点击的数据
  const [currentRow, setCurrentRow] = useState<API.CourseInfoVO>();

  /**
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (row: API.CourseInfoVO) => {
    const hide = message.loading('正在删除');
    if (!row) return true;
    try {
      await deleteCourseInfoUsingDelete({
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
   * 下载文件
   *
   * @param row
   */
  const handleDownload = async (row: API.CourseInfoVO) => {
    const hide = message.loading('正在获取');
    if (!row) return true;
    try {
      const response = await downloadZipFileUsingGet({ courseId: row.id || -1 });
      hide();
      const url = response.data
      if (url) {
        window.location.href = url;
        message.success('获取成功');
      }
    } catch (error: any) {
      hide();
      message.error('下载失败，' + error.message);
      return false;
    }
  };

  // 导出未交名单
  const handleExport = async (row: API.CourseInfoVO) => {
    const hide = message.loading('正在获取');
    if (!row) return true;
    try {
      hide();
      location.href = `/api/submission/export/${row.id ?? -1}`;
      message.success('获取成功');
    } catch (error: any) {
      hide();
      message.error('导出失败，' + error.message);
      return false;
    }
  };

  /**
   * 表格列配置
   */
  const columns: ProColumns<API.CourseInfoVO>[] = [
    {
      title: '作业名',
      dataIndex: 'courseName',
      valueType: 'text',
      hideInForm: updateModalVisible,
    },
    {
      title: '作业描述',
      dataIndex: 'courseDesc',
      valueType: 'text',
      ellipsis: true,
      hideInSearch: true,
      hideInForm: updateModalVisible,
      fieldProps: {
        placeholder: '选填',
      }
    },
    {
      title: '提交格式',
      dataIndex: 'courseType',
      valueType: 'select',
      ellipsis: true,
      hideInSearch: true,
      hideInForm: updateModalVisible,
      fieldProps: {
        options: [
          { label: '.zip, .rar', value: '.zip, .rar' },
          { label: '.doc, .docx', value: '.doc, .docx' },
        ]
      }
    },
    {
      title: '命名格式',
      dataIndex: 'namingFormat',
      valueType: 'text',
      ellipsis: true,
      hideInSearch: true,
      hideInForm: updateModalVisible,
      fieldProps: {
        placeholder: '示例：{studentNumber}-{studentName}-软件工程-4'
      },
      formItemProps: {
        rules: [
          {
            validator: async (rule, value) => {
              const regex = /\{([^}]+)\}/g;
              let match;
              while ((match = regex.exec(value)) !== null) {
                const content = match[1];
                if (content !== 'studentNumber' && content !== 'studentName') {
                  return Promise.reject(new Error('{}中内容必须为 studentNumber 或 studentName'));
                }
              }
              return Promise.resolve();
            }
          }
        ],
        initialValue: '{studentNumber}-{studentName}-软件工程-4',
      }
    },
    {
      title: '发布到班级',
      dataIndex: 'className',
      valueType: 'text',
      hideInForm: true,
    },
    {
      title: '发布到班级',
      dataIndex: 'classId',
      valueType: 'select',
      hideInTable: true,
      hideInSearch: true,
      hideInForm: updateModalVisible,
      request: async () => {
        const { data } = await listStudentCreatedClassUsingGet();
        if (!data) return [];
        return data.map((cls) => ({
          label: cls.className,
          value: cls.id,
        }));
      },
    },
    {
      title: '已提交人数',
      dataIndex: 'submittedNum',
      valueType: 'digit',
      hideInForm: true,
      hideInSearch: true,
    },
    {
      title: '状态',
      dataIndex: 'courseStatus',
      valueEnum: {
        collecting: { text: '收集中', status: 'Processing' },
        expired: { text: '已截止', status: 'Error' },
      },
      hideInForm: true,
    },
    {
      title: '截止时间',
      dataIndex: 'expireTime',
      valueType: 'dateTime',
      hideInSearch: true,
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
          <Typography.Link
            onClick={() => {
              handleDownload(record);
            }}
          >
            下载
          </Typography.Link>
          <Typography.Link
            onClick={() => {
              handleExport(record);
            }}
          >
            导出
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
      <ProTable<API.CourseInfoVO>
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

          const { data, code } = await listCourseInfoVoByPageUsingPost({
            ...params,
            sortField,
            sortOrder,
            ...filter,
          } as API.CourseInfoQueryRequest);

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
    </PageContainer>
  );
};
export default CourseInfoAdminPage;
