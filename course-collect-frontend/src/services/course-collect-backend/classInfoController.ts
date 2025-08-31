// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** addClassInfo POST /api/classInfo/add */
export async function addClassInfoUsingPost(
  body: API.ClassInfoAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/classInfo/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** addStudentToClass POST /api/classInfo/add/student */
export async function addStudentToClassUsingPost(
  body: API.StudentClassAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/classInfo/add/student', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** addStudentToClassBatch POST /api/classInfo/add/student/batch */
export async function addStudentToClassBatchUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.addStudentToClassBatchUsingPOSTParams,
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

  return request<API.BaseResponseInt_>('/api/classInfo/add/student/batch', {
    method: 'POST',
    params: {
      ...params,
    },
    data: formData,
    requestType: 'form',
    ...(options || {}),
  });
}

/** deleteClassInfo DELETE /api/classInfo/delete */
export async function deleteClassInfoUsingDelete(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/classInfo/delete', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** deleteStudentFromClass DELETE /api/classInfo/delete/student */
export async function deleteStudentFromClassUsingDelete(
  body: API.StudentClassDeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/classInfo/delete/student', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** getClassInfoVOById GET /api/classInfo/get/vo */
export async function getClassInfoVoByIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getClassInfoVOByIdUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseClassInfoVO_>('/api/classInfo/get/vo', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}

/** listClassInfoVOByPage POST /api/classInfo/list/page/vo */
export async function listClassInfoVoByPageUsingPost(
  body: API.ClassInfoQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageClassInfoVO_>('/api/classInfo/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listStudentCreatedClass GET /api/classInfo/list/vo} */
export async function listStudentCreatedClassUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseListClassInfoVO_>('/api/classInfo/list/vo}', {
    method: 'GET',
    ...(options || {}),
  });
}

/** updateClassInfo PUT /api/classInfo/update */
export async function updateClassInfoUsingPut(
  body: API.ClassInfoUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/classInfo/update', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
