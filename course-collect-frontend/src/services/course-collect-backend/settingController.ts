// @ts-ignore
/* eslint-disable */
import { request } from '@umijs/max';

/** getMaxShowDay GET /api/setting/course/show */
export async function getMaxShowDayUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseInt_>('/api/setting/course/show', {
    method: 'GET',
    ...(options || {}),
  });
}

/** setMaxShowDay PUT /api/setting/course/show */
export async function setMaxShowDayUsingPut(body: number, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean_>('/api/setting/course/show', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}

/** getMaxFileSize GET /api/setting/file/size/max */
export async function getMaxFileSizeUsingGet(options?: { [key: string]: any }) {
  return request<API.BaseResponseInt_>('/api/setting/file/size/max', {
    method: 'GET',
    ...(options || {}),
  });
}

/** setMaxFileSize PUT /api/setting/file/size/max */
export async function setMaxFileSizeUsingPut(body: number, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean_>('/api/setting/file/size/max', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  });
}
