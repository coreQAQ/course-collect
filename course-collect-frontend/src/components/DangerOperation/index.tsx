import '@umijs/max';
import {Popconfirm, Typography} from 'antd';
import React from 'react';

interface Props {
  text: string;
  onConfirm: () => void;
}

const DangerOperation: React.FC<Props> = (props) => {
  return (
    <Popconfirm
      title="再次确认"
      onConfirm={props.onConfirm}
      okText="确定"
      cancelText="取消"
    >
      <Typography.Link type="danger">
        {props.text}
      </Typography.Link>
    </Popconfirm>
  );
};
export default DangerOperation;
