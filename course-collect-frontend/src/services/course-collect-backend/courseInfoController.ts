// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** addCourseInfo POST /api/courseInfo/add */
export async function addCourseInfoUsingPost(
  body: API.CourseInfoAddRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseLong_>('/api/courseInfo/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** deleteCourseInfo DELETE /api/courseInfo/delete */
export async function deleteCourseInfoUsingDelete(
  body: API.DeleteRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/courseInfo/delete', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listCourseInfoVOByPage POST /api/courseInfo/list/page/vo */
export async function listCourseInfoVoByPageUsingPost(
  body: API.CourseInfoQueryRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponsePageCourseInfoVO_>('/api/courseInfo/list/page/vo', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** listCourseInfoVOByClassId GET /api/courseInfo/list/vo/${param0} */
export async function listCourseInfoVoByClassIdUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listCourseInfoVOByClassIdUsingGETParams,
  options?: { [key: string]: any },
) {
  const { classId: param0, ...queryParams } = params;
  return request<API.BaseResponseListCourseInfoVO_>(`/api/courseInfo/list/vo/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** updateCourseInfo PUT /api/courseInfo/update */
export async function updateCourseInfoUsingPut(
  body: API.CourseInfoUpdateRequest,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseBoolean_>('/api/courseInfo/update', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
