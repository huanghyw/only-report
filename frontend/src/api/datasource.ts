import request from '@/utils/request'

export interface Datasource {
  id: number
  name: string
  type: string
  host?: string
  port?: number
  databaseName?: string
  status: number
  remark?: string
  createdTime?: string
}

export interface DatasourceForm {
  id?: number
  name: string
  type: 'mysql' | 'postgresql' | 'api'
  host?: string
  port?: number
  databaseName?: string
  username?: string
  password?: string
  apiUrl?: string
  apiMethod?: string
  apiHeaders?: string
  apiBody?: string
  status?: number
  remark?: string
}

export function getDatasourceList() {
  return request.get<any, Datasource[]>('/api/datasource/list')
}

export function getDatasourceDetail(id: number) {
  return request.get<any, Datasource>(`/api/datasource/${id}`)
}

export function createDatasource(data: DatasourceForm) {
  return request.post<any, number>('/api/datasource', data)
}

export function updateDatasource(id: number, data: DatasourceForm) {
  return request.put(`/api/datasource/${id}`, data)
}

export function deleteDatasource(id: number) {
  return request.delete(`/api/datasource/${id}`)
}

export function testConnection(data: DatasourceForm) {
  return request.post<any, { success: boolean; message: string; time: number }>('/api/datasource/test', data)
}
