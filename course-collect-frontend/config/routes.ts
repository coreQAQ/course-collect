export default [
  {
    path: '/user',
    layout: false,
    routes: [
      { path: '/user/login', component: './User/Login' },
      { path: '/user/register', component: './User/Register' },
    ],
  },
  {
    path: '/admin',
    icon: 'crown',
    name: '管理页',
    access: 'canAdmin',
    routes: [
      { path: '/admin', redirect: '/admin/student' },
      { icon: 'table', path: '/admin/student', component: './Admin/Student', name: '学生管理' },
      { icon: 'table', path: '/admin/class', component: './Admin/ClassInfo', name: '班级管理' },
      { icon: 'table', path: '/admin/course', component: './Admin/Course', name: '作业管理' },
      { icon: 'table', path: '/admin/setting', component: './Admin/SettingPage', name: '全局设置' },
    ],
  },
  { path: '/submit', icon: 'cloudUpload', component: './SubmitPage', name: '提交页' },
  { path: '/', redirect: '/submit' },
  { path: '*', layout: false, component: './404' },
];
