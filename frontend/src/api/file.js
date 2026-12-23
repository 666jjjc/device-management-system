import request from '@/utils/request'

export const operLogPageApi = (params) => request.get('/monitor/log/page', { params })

export const uploadFileApi = (file, module = 'device') => {
  const form = new FormData()
  form.append('file', file)
  form.append('module', module)
  return request.post('/file/upload', form, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const deleteFileApi = (objectName) => request.delete('/file', { params: { objectName } })
export const presignedUrlApi = (objectName) => request.get('/file/presigned', { params: { objectName } })
