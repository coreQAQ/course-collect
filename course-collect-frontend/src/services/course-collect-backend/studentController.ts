// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** addStudent POST /api/student/add */
export async function addStudentUsingPost(
  body: API.StudentAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/student/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** addStudentBatch POST /api/student/add/batch */
export async function addStudentBatchUsingPost(
  body: {},
  file?: File,
  options?: { [key: string]: any },
) {
  const formData = new FormData();

  if (file) {
    formData.append('file', file);
  }

  Object.keys(body).forEach((ele) => {
    const item = (body as any)[ele];

    if (item !== undefined && item !== null) {
      if (typeof item === 'object' && !(item instanceof File)) {
        if (item instanceof Array) {
          item.forEach((f) => formData.append(ele, f || ''));
        } else {
          formData.append(ele, JSON.stringify(item));
        }
      } else {
        formData.append(ele, item);
      }
    }
  });

  return request<API.BaseResponseInt_>('/api/student/add/batch', {
    method: 'POST',
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}

/** deleteStudent DELETE /api/student/delete */
export async function deleteStudentUsingDelete(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/student/delete', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** getStudentById GET /api/student/get */
export async function getStudentByIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getStudentByIdUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseStudent_>('/api/student/get', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** getLoginStudent GET /api/student/get/login */
export async function getLoginStudentUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseStudentVO_>('/api/student/get/login', {
    method: 'GET',
    ...(options || {}),
  });
}

/** getStudentVOById GET /api/student/get/vo */
export async function getStudentVoByIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getStudentVOByIdUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseStudentVO_>('/api/student/get/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** listStudentByPage POST /api/student/list/page */
export async function listStudentByPageUsingPost(
  body: API.StudentQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageStudent_>('/api/student/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listStudentVOByPage POST /api/student/list/page/vo */
export async function listStudentVoByPageUsingPost(
  body: API.StudentQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageStudentVO_>('/api/student/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** studentLogin POST /api/student/login */
export async function studentLoginUsingPost(
  body: API.StudentLoginRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseStudentVO_>('/api/student/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** studentLogout POST /api/student/logout */
export async function studentLogoutUsingPost(options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean_>('/api/student/logout', {
    method: 'POST',
    ...(options || {}),
  });
}

/** studentRegister POST /api/student/register */
export async function studentRegisterUsingPost(
  body: API.StudentRegisterRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/student/register', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** resetPassword PUT /api/student/reset/password/${param0} */
export async function resetPasswordUsingPut(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.resetPasswordUsingPUTParams,
  options?: { [key: string]: any },
) {
  const { id: param0, ...queryParams } = params;
  return request<API.BaseResponseBoolean_>(`/api/student/reset/password/${param0}`, {
    method: 'PUT',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** updateStudent PUT /api/student/update */
export async function updateStudentUsingPut(
  body: API.StudentUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/student/update', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** updateMyStudent PUT /api/student/update/my */
export async function updateMyStudentUsingPut(
  body: API.StudentUpdateMyRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/student/update/my', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
