import request from '@/utils/request'

export interface Report {
  id: number
  name: string
  description?: string
  thumbnail?: string
  status: number
  viewCount: number
  chartCount: number
  createdTime?: string
  updatedTime?: string
}

export interface Chart {
  id?: number
  title: string
  chartType: 'line' | 'bar' | 'pie' | 'radar' | 'scatter'
  config?: string
  dataConfig?: DataConfig
  positionX?: number
  positionY?: number
  width?: number
  height?: number
}

export interface DataConfig {
  datasourceId: number
  sql: string
  fieldMapping: {
    xField: string
    yField: string
    groupField?: string
  }
}

export interface ReportForm {
  id?: number
  name: string
  description?: string
  thumbnail?: string
  charts?: Chart[]
  status?: number
}

export function getReportList() {
  return request.get<any, Report[]>('/api/report/list')
}

export function getReportDetail(id: number) {
  return request.get<any, Report>(`/api/report/${id}`)
}

export function createReport(data: ReportForm) {
  return request.post<any, number>('/api/report', data)
}

export function updateReport(id: number, data: ReportForm) {
  return request.put(`/api/report/${id}`, data)
}

export function deleteReport(id: number) {
  return request.delete(`/api/report/${id}`)
}
