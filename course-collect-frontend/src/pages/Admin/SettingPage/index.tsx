import React, { useEffect, useState } from 'react';
import { Card, InputNumber, Button, Form, message, Tooltip } from 'antd';
import { PageContainer } from '@ant-design/pro-components';
import { getMaxFileSizeUsingGet, getMaxShowDayUsingGet, setMaxFileSizeUsingPut, setMaxShowDayUsingPut } from '@/services/course-collect-backend/settingController';

const SettingPage: React.FC = () => {
  const [uploadLimit, setUploadLimit] = useState<number>();
  const [maxShowDay, setMaxShowDay] = useState<number>();
  const [isEditingUploadLimit, setIsEditingUploadLimit] = useState<boolean>(false);
  const [isEditingMaxShowDay, setIsEditingMaxShowDay] = useState<boolean>(false);

  const handleUploadLimitSubmit = async () => {
    const hide = message.loading('正在更新');
    try {
      hide();
      const res = await setMaxFileSizeUsingPut(uploadLimit ?? -1);
      setIsEditingUploadLimit(false);
      message.success(`上传文件最大值已更新`);
      return true;
    } catch (error: any) {
      hide();
      message.error('更新失败, ' + error.message);
      return false;
    }
  };

  const handleMaxShowDaySubmit = async () => {
    const hide = message.loading('正在更新');
    try {
      hide();
      const res = await setMaxShowDayUsingPut(maxShowDay ?? -1);
      setIsEditingMaxShowDay(false);
      message.success(`展示作业的最大截止天数已更新`);
      return true;
    } catch (error: any) {
      hide();
      message.error('更新失败, ' + error.message);
      return false;
    }
  };

  // 加载数据
  useEffect(() => {
    getMaxFileSizeUsingGet().then((res) => {
      res.data && setUploadLimit(res.data);
    });
    getMaxShowDayUsingGet().then((res) => {
      res.data && setMaxShowDay(res.data);
    });
  }, []);

  return (
    <PageContainer
      title={false}
    >
      <Card title="全局设置" bordered={false}>
        <Form layout="inline">
          <Form.Item label="上传文件最大值 (MB)">
          <Tooltip title="最大为500MB">
              <InputNumber
                min={1}
                max={500}
                value={uploadLimit}
                onChange={(value) => setUploadLimit(value ?? -1)}
                disabled={!isEditingUploadLimit}
              />
            </Tooltip>
          </Form.Item>
          {isEditingUploadLimit ? (
            <Button type="primary" onClick={handleUploadLimitSubmit}>
              提交
            </Button>
          ) : (
            <Button onClick={() => setIsEditingUploadLimit(true)}>修改</Button>
          )}
        </Form>
        <Form layout="inline" style={{ marginTop: 16 }}>
          <Form.Item label="班级管理中展示已截止多少天内的作业(天)">
            <InputNumber
              min={1}
              value={maxShowDay}
              onChange={(value) => setMaxShowDay(value ?? -1)}
              disabled={!isEditingMaxShowDay}
            />
          </Form.Item>
          {isEditingMaxShowDay ? (
            <Button type="primary" onClick={handleMaxShowDaySubmit}>
              提交
            </Button>
          ) : (
            <Button onClick={() => setIsEditingMaxShowDay(true)}>修改</Button>
          )}
        </Form>
      </Card>
    </PageContainer>
  );
};

export default SettingPage;