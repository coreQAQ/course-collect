  import { FileTextOutlined } from '@ant-design/icons';
import { DefaultFooter } from '@ant-design/pro-components';
import '@umijs/max';
import React from 'react';

const Footer: React.FC = () => {
  const defaultMessage = '酷睿';
  const currentYear = new Date().getFullYear();
  return (
    <DefaultFooter
      style={{
        background: 'none',
      }}
      copyright={`${currentYear} ${defaultMessage}`}
      links={[
        {
          key: 'doc',
          title: (
            <>
              <FileTextOutlined /> 使用文档
            </>
          ),
          href: '/course-collect/docs/学生/快速入门',
          blankTarget: true,
        },
      ]}
    />
  );
};
export default Footer;
