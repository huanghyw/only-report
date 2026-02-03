import request from '@/utils/request'

export function exportPdf(reportId: number) {
  return request.post<any, Blob>(`/api/export/pdf/${reportId}`, {}, {
    responseType: 'blob'
  })
}

export function exportExcel(reportId: number) {
  return request.post<any, Blob>(`/api/export/excel/${reportId}`, {}, {
    responseType: 'blob'
  })
}

export function exportImage(reportId: number) {
  return request.post<any, Blob>(`/api/export/image/${reportId}`, {}, {
    responseType: 'blob'
  })
}

export function downloadFile(blob: Blob, fileName: string) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = fileName
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
