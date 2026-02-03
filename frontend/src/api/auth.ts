import request from '@/utils/request'

export interface LoginParams {
  username: string
  password: string
}

export interface LoginResult {
  userId: number
  username: string
  nickname: string
  avatar: string
  role: string
  token: string
}

export interface RegisterParams {
  username: string
  password: string
  nickname?: string
}

export function login(data: LoginParams) {
  return request.post<LoginResult>('/api/auth/login', data)
}

export function register(data: RegisterParams) {
  return request.post('/api/auth/register', data)
}

export function getProfile() {
  return request.get('/api/auth/profile')
}

export function logout() {
  return request.post('/api/auth/logout')
}
