import CreateModal from './components/CreateModal';
import {listCourseInfoVoByClassIdUsingGet} from '@/services/course-collect-backend/courseInfoController';
import {PlusOutlined} from '@ant-design/icons';
import type {ActionType, ProColumns} from '@ant-design/pro-components';
import {ProTable} from '@ant-design/pro-components';
import '@umijs/max';
import {Button, message, Popconfirm, Space, Tag, Typography} from 'antd';
import React, {useEffect, useRef, useState} from 'react';
import {resetPasswordUsingPut} from "@/services/course-collect-backend/studentController";
import CreateBatchModal from './components/CreateBatchModal';
import {getClassSubmissionUsingPost} from "@/services/course-collect-backend/submissionController";
import {deleteStudentFromClassUsingDelete} from "@/services/course-collect-backend/classInfoController";
import DangerOperation from "@/components/DangerOperation";

interface Props {
  classId: number;
}

/**
 * 班级提交情况页面
 *
 * @constructor
 */
const ClassDetail: React.FC<Props> = (props) => {
  const { classId } = props;
  // 是否显示新建窗口
  const [createModalVisible, setCreateModalVisible] = useState<boolean>(false);
  // 是否显示批量添加窗口
  const [createBatchModalVisible, setCreateBatchModalVisible] = useState<boolean>(false);
  // 作业信息列表
  const [courseList, setCourseList] = useState<API.CourseInfoVO[]>([]);
  const actionRef = useRef<ActionType>();

  useEffect(() => {
    listCourseInfoVoByClassIdUsingGet({ classId }).then((res) => {
      setCourseList(res.data || []);
    });
  }, []);

  /**
   * 重置密码
   *
   * @param row
   */
  const handleReset = async (row: API.StudentSubmissionVO) => {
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
   * 删除节点
   *
   * @param row
   */
  const handleDelete = async (fields: API.StudentClassDeleteRequest) => {
    const hide = message.loading('正在删除');
    if (!fields) return true;
    try {
      await deleteStudentFromClassUsingDelete(fields);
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

  const getColumns = () => {
    const columns: ProColumns<API.StudentSubmissionVO>[] = [
      {
        title: '学号',
        dataIndex: 'stuNumber',
        valueType: 'text',
        width: 100,
        fixed: 'left',
      },
      {
        title: '姓名',
        dataIndex: 'stuName',
        valueType: 'text',
        width: 100,
        hideInForm: true,
        fixed: 'left',
      },
    ];
    courseList.forEach((item) => {
      columns.push({
        title: item.courseName,
        dataIndex: `course${item.id}`,
        align: 'center',
        valueType: 'text',
        sorter: (a, b) => {
          const getSubmitStatus = (record: API.StudentSubmissionVO, courseId: number): number => {
            const submissionMap = record.submissionMap;
            if (submissionMap) {
              return submissionMap[courseId]?.submitStatus || -1;
            }
            return -1;
          }
          const aSubmitStatus = getSubmitStatus(a, item.id || -1);
          const bSubmitStatus = getSubmitStatus(b, item.id || -1);
          return aSubmitStatus - bSubmitStatus;
        },
        sortDirections: ['ascend'],
        showSorterTooltip: {
          title: '点击优先展示未提交',
        },
        hideInSearch: true,
        hideInForm: true,
        render: (_, record) => {
          const submissionMap = record.submissionMap;
          if (submissionMap) {
            const submitStatus = submissionMap[item.id || -1]?.submitStatus;
            if (submitStatus ===0) return <Tag color={'red'} >未提交</Tag>;
            if (submitStatus ===1) return <Tag color={'green'} >已提交</Tag>;
          }
          return <Tag color={'yellow'} >未知状态</Tag>;
        }
      });
    });
    columns.push({
      title: '操作',
      dataIndex: 'option',
      valueType: 'option',
      fixed: 'right',
      render: (_, record) => (
        <Space size="middle">
          <DangerOperation
            onConfirm={() => handleReset(record)}
            text="重置密码"
          />
          <DangerOperation
            onConfirm={() => handleDelete({stuId: record.id, classId: classId})}
            text="移出班级"
          />
        </Space>
      ),
    });
    return columns;
  }

  /**
   * 表格列配置
   */
  const columns: ProColumns<API.StudentSubmissionVO>[] = getColumns();
  return (
    <>
      <ProTable<API.StudentSubmissionVO>
        headerTitle={'班级内提交情况'}
        actionRef={actionRef}
        rowKey="key"
        search={{
          labelWidth: 120,
        }}
        scroll={{ x: 'max-content' }}
        toolBarRender={() => [
          <Button
            type="primary"
            key="primary"
            onClick={() => {
              setCreateModalVisible(true);
            }}
          >
            <PlusOutlined /> 添加学生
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
        request={async (params) => {
          const { data, code } = await getClassSubmissionUsingPost({classId: classId}, params);
          return {
            success: code === 0,
            data: data || [],
            total: Number(data) || 0,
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
        classId={classId}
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
        classId={classId}
      />
    </>
  );
};
export default ClassDetail;
