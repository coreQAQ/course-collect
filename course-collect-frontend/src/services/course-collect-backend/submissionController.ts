// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** getClassSubmission POST /api/submission/class/${param0} */
export async function getClassSubmissionUsingPost(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getClassSubmissionUsingPOSTParams,
  body: API.StudentQueryRequest,
  options?: { [key: string]: any },
) {
  const { classId: param0, ...queryParams } = params;
  return request<API.BaseResponseListStudentSubmissionVO_>(`/api/submission/class/${param0}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    params: { ...queryParams },
    data: body,
    ...(options || {}),
  });
}

/** exportSubmission GET /api/submission/export/${param0} */
export async function exportSubmissionUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.exportSubmissionUsingGETParams,
  options?: { [key: string]: any },
) {
  const { courseId: param0, ...queryParams } = params;
  return request<any>(`/api/submission/export/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  });
}

/** getCurrentStudentSubmission GET /api/submission/student/current */
export async function getCurrentStudentSubmissionUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getCurrentStudentSubmissionUsingGETParams,
  options?: { [key: string]: any },
) {
  return request<API.BaseResponseListSubmissionVO_>('/api/submission/student/current', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  });
}
