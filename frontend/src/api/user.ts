import request from '@/utils/request'
import type { Result, UserVO } from '@/types'

export interface LoginParams {
  username: string
  password: string
}

export interface RegisterParams {
  username: string
  password: string
  nickname: string
}

export const login = (params: LoginParams) =>
  request.post<Result<UserVO>>('/user/login', params)

export const register = (params: RegisterParams) =>
  request.post<Result<UserVO>>('/user/register', params)

export const getCurrentUser = () =>
  request.get<Result<UserVO>>('/user/current')
