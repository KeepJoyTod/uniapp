import { post, get } from './request'

export interface LoginResponse {
  token: string
  phone: string
  name?: string
}

export async function login(phone: string, code: string): Promise<LoginResponse> {
  const res = await post('/api/customer/auth/login', { phone, code })
  return res.data
}

export async function sendCode(phone: string): Promise<void> {
  await post('/api/customer/auth/send-code', { phone })
}

export async function getProfile(): Promise<any> {
  const res = await get('/api/customer/profile')
  return res.data
}

export async function updateProfile(data: Record<string, any>): Promise<any> {
  const res = await post('/api/customer/profile', data)
  return res.data
}
