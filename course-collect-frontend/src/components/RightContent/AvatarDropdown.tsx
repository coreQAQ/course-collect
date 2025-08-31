import { studentLogoutUsingPost, updateMyStudentUsingPut } from '@/services/course-collect-backend/studentController';
import { LogoutOutlined, SettingOutlined, UserOutlined } from '@ant-design/icons';
import { ProForm, ProFormText } from '@ant-design/pro-components';
import { history, useModel } from '@umijs/max';
import { Avatar, Button, message, Modal, Space } from 'antd';
import { stringify } from 'querystring';
import type { MenuInfo } from 'rc-menu/lib/interface';
import React, { useCallback, useEffect, useState } from 'react';
import { flushSync } from 'react-dom';
import { Link } from 'umi';
import HeaderDropdown from '../HeaderDropdown';

export type GlobalHeaderRightProps = {
  menu?: boolean;
};

export const AvatarDropdown: React.FC<GlobalHeaderRightProps> = ({ menu }) => {
  /**
   * 退出登录，并且将当前的 url 保存
   */
  const loginOut = async () => {
    await studentLogoutUsingPost();
    const { search, pathname } = window.location;
    const urlParams = new URL(window.location.href).searchParams;
    /** 此方法会跳转到 redirect 参数所在的位置 */
    const redirect = urlParams.get('redirect');
    // Note: There may be security issues, please note
    if (window.location.pathname !== '/user/login' && !redirect) {
      history.replace({
        pathname: '/user/login',
        search: stringify({
          redirect: pathname + search,
        }),
      });
    }
  };

  const handleUpdatePassword = async (values: API.StudentUpdateMyRequest) => {
    try {
      await updateMyStudentUsingPut(values);
      message.success('修改成功');
      setSettingVisible(false);
    } catch (error: any) {
      message.error('修改失败，' + error.message);
    }
  }

  const { initialState, setInitialState } = useModel('@@initialState');
  const { currentUser } = initialState || {};
  // 控制修改密码窗口
  const [settingVisible, setSettingVisible] = useState<boolean>(false);

  const onMenuClick = useCallback(
    (event: MenuInfo) => {
      const { key } = event;
      if (key === 'logout') {
        flushSync(() => {
          setInitialState((s) => ({ ...s, currentUser: undefined }));
        });
        loginOut();
        return;
      }
      if (key === 'setting') {
        setSettingVisible(true);
        return;
      }
      if (key === 'center') {
        message.info(`学号：${currentUser?.stuNumber}`);
        message.info(`姓名：${currentUser?.stuName}`);
        return;
      }
      history.push(`/account/${key}`);
    },
    [currentUser, setInitialState],
  );

  if (!currentUser) {
    return (
      <Link to="/user/login">
        <Button type="primary" shape="round">
          登录
        </Button>
      </Link>
    );
  }

  const menuItems = [
    ...(menu
      ? [
          {
            key: 'center',
            icon: <UserOutlined />,
            label: '个人信息',
          },
          {
            key: 'setting',
            icon: <SettingOutlined />,
            label: '修改密码',
          },
          {
            type: 'divider' as const,
          },
        ]
      : []),
    {
      key: 'logout',
      icon: <LogoutOutlined />,
      label: '退出登录',
    },
  ];

  return (
    <>
      <HeaderDropdown
        menu={{
          selectedKeys: [],
          onClick: onMenuClick,
          items: menuItems,
        }}
      >
        <Space>
          {currentUser?.avatarUrl ? (
            <Avatar size="small" src={currentUser?.avatarUrl} />
          ) : (
            <Avatar size="small" icon={<UserOutlined />} />
          )}
          <span className="anticon">{currentUser?.stuName ?? '无名'}</span>
        </Space>
      </HeaderDropdown>
      <Modal
        destroyOnClose
        title="修改密码"
        open={settingVisible}
        footer={null}
        onCancel={() => setSettingVisible(false)}
      >
        <ProForm
          onFinish={async (values) => {
            handleUpdatePassword(values)
          }}
        >
          <ProFormText
            name="stuPassword"
            label="新密码"
          />
        </ProForm>
      </Modal>
    </>
  );
};