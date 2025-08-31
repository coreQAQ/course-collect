import { ProLayoutProps } from '@ant-design/pro-components';

/**
 * 默认设置
 */
const Settings: ProLayoutProps & {
  pwa?: boolean;
  logo?: string;
} = {
  navTheme: 'light',
  splitMenus: false,
  colorPrimary: '#1890ff', // 拂晓蓝
  layout: 'top', // 侧边栏布局，可选值有 side、top、mix
  contentWidth: 'Fixed', // 内容区域宽度，可选值有 Fluid、Fixed
  fixedHeader: false,
  fixSiderbar: true,
  colorWeak: false,
  title: 'course-collect',
  pwa: true,
  iconfontUrl: '',
  token: {
    // 参见ts声明，demo 见文档，通过token 修改样式
    //https://procomponents.ant.design/components/layout#%E9%80%9A%E8%BF%87-token-%E4%BF%AE%E6%94%B9%E6%A0%B7%E5%BC%8F
  },
};

export default Settings;
