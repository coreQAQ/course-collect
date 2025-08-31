import { getCurrentStudentSubmissionUsingGet } from '@/services/course-collect-backend/submissionController';
import { ActionType, Key, PageContainer, ProList } from '@ant-design/pro-components';
import '@umijs/max';
import { Descriptions, Select, Space, Tag, Typography } from "antd";
import React, { useEffect, useRef, useState } from 'react';
import SubmitModal from './components/SubmitModal';
import { getMaxFileSizeUsingGet } from '@/services/course-collect-backend/settingController';
import { CheckCircleOutlined, CloseCircleOutlined, ExclamationCircleOutlined, SyncOutlined } from '@ant-design/icons';

/**
 * 提交页面
 *
 * @constructor
 */
const SubmitPage: React.FC = () => {
  // 当前用户点击的数据
  const [currentRow, setCurrentRow] = useState<API.SubmissionVO>();
  // 展开行的key
  const [expandedRowKeys, setExpandedRowKeys] = useState<readonly Key[]>([]);
  // 提交弹窗是否可见
  const [submitModalVisible, setSubmitModalVisible] = useState<boolean>(false);
  // 展示作业的最大截止天数
  const [showDay, setShowDay] = useState<number>(3);
  // 上传文件最大大小
  const [maxFileSize, setMaxFileSize] = useState<number>(20);

  useEffect(() => {
    getMaxFileSizeUsingGet().then((res) => {
      setMaxFileSize(res.data ?? 20);
    });
  }, [])

  const actionRef = useRef<ActionType>();

  const handleRowClick = (record: API.SubmissionVO) => {
    const key = record.courseId;
    if (!key) return;
    setExpandedRowKeys((prevKeys) => {
      if (prevKeys.includes(key)) {
        // 如果已经展开，则关闭
        return prevKeys.filter(k => k !== key);
      } else {
        // 如果未展开，则展开
        return [...prevKeys, key];
      }
    });
  };

  return (
    <PageContainer>
      <ProList<API.SubmissionVO>
        actionRef={actionRef}
        rowKey="courseId"
        headerTitle="作业列表"
        expandable={{ expandedRowKeys, onExpandedRowsChange: setExpandedRowKeys }}
        request={async () => {
          const { data, code } = await getCurrentStudentSubmissionUsingGet({ showDay: showDay });
          return {
            success: code === 0,
            data: data,
            total: data?.length,
          }
        }}
        onRow={(record) => ({
          onClick: () => handleRowClick(record),
          style: { cursor: 'pointer' },
        })}
        pagination={{ pageSize: 20 }}
        toolBarRender={() => [
          <Select key="showDay" defaultValue={3} style={{ width: 140 }}
            onChange={(value) => {
              setShowDay(value);
              if (actionRef.current)
                actionRef.current.reload();
            }}>
            <Select.Option value={3}>已截止3天内</Select.Option>
            <Select.Option value={7}>已截止7天内</Select.Option>
            <Select.Option value={15}>已截止15天内</Select.Option>
            <Select.Option value={30}>已截止30天内</Select.Option>
          </Select>,
        ]}
        metas={{
          title: {
            dataIndex: 'courseName'
          },
          subTitle: {
            render: (_, record) => {
              // 标签1显示课程状态：收集中/已截止
              const courseStatusColor = record.courseStatus === 'collecting' ? 'processing' : 'error';
              const courseStatusText = record.courseStatus === 'collecting' ? '收集中' : '已截止';
              const courseStatusIcon = record.courseStatus === 'collecting' ? <SyncOutlined spin /> : <CloseCircleOutlined />;
              // 标签2显示提交情况：未提交/已提交
              const submitStatusColor = record.submitStatus === 1 ? 'success' : 'warning';
              const submitStatusText = record.submitStatus === 1 ? '已提交' : '未提交';
              const submitStatusIcon = record.submitStatus === 1 ? <CheckCircleOutlined /> : <ExclamationCircleOutlined />;
              return (
                <Space size={0}>
                  <Tag icon={courseStatusIcon} color={courseStatusColor}>{courseStatusText}</Tag>
                  <Tag icon={submitStatusIcon} color={submitStatusColor}>{submitStatusText}</Tag>
                </Space>
              );
            },
          },
          description: {
            render: (_, item) => {
              return (
                <Descriptions>
                  <Descriptions.Item label="作业描述">{item.courseDesc}</Descriptions.Item>
                  <Descriptions.Item label="提交类型">{item.courseType}</Descriptions.Item>
                  <Descriptions.Item label="最近一次提交">{item.submitStatus === 0 ? '暂未提交' : item.submitTime}</Descriptions.Item>
                  <Descriptions.Item label="作业状态">{item.courseStatus === 'collecting' ? '收集中' : '已截止'}</Descriptions.Item>
                  <Descriptions.Item label="截止时间">{item.expireTime}</Descriptions.Item>
                </Descriptions>
              );
            },
          },
          actions: {
            render: (_, record) => {
              return (
                <Typography.Link
                  onClick={() => {
                    setCurrentRow(record);
                    setSubmitModalVisible(true);
                  }}
                >
                  提交
                </Typography.Link>
              )
            },
          },
        }}
      />
      <SubmitModal
        visible={submitModalVisible}
        onCancel={() => setSubmitModalVisible(false)}
        onSubmit={() => {
          setSubmitModalVisible(false);
          actionRef.current?.reload();
        }}
        courseId={currentRow?.courseId || -1}
        courseType={currentRow?.courseType || ''}
        maxFileSize={maxFileSize}
      />
    </PageContainer>
  );
};
export default SubmitPage;
