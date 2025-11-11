import axios from 'axios'

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

export const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor for error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export interface AuthRequest {
  email: string
  password: string
}

export interface AuthResponse {
  token: string
  type: string
  userId: string
  email: string
  roles: string[]
}

export interface ImageMetadata {
  id: string
  storagePath: string
  thumbnailUrl: string
  downloadUrl: string
  width: number
  height: number
  mimeType: string
  size: number
  originalFilename: string
  createdAt: string
}

export interface TransformOperation {
  op: string
  x?: number
  y?: number
  w?: number
  h?: number
  width?: number
  height?: number
  name?: string
  brightness?: number
  contrast?: number
  saturation?: number
  angle?: number
  horizontal?: boolean
  vertical?: boolean
}

export interface TransformRequest {
  pipeline: TransformOperation[]
  outputFormat?: string
  quality?: number
}

// Auth API
export const authApi = {
  register: (data: AuthRequest) => api.post<AuthResponse>('/api/v1/auth/register', data),
  login: (data: AuthRequest) => api.post<AuthResponse>('/api/v1/auth/login', data),
}

// Image API
export const imageApi = {
  upload: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/api/v1/images', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
  },
  getAll: (page = 0, size = 20) => 
    api.get<{ content: ImageMetadata[] }>(`/api/v1/images?page=${page}&size=${size}`),
  getById: (id: string) => api.get<ImageMetadata>(`/api/v1/images/${id}`),
  delete: (id: string) => api.delete(`/api/v1/images/${id}`),
  transform: (id: string, request: TransformRequest) => 
    api.post(`/api/v1/images/${id}/transform`, request),
}

// Job API
export const jobApi = {
  create: (imageId: string, type: string, parameters?: any) =>
    api.post('/api/v1/jobs', { imageId, type, parameters }),
  getStatus: (jobId: string) => api.get(`/api/v1/jobs/${jobId}`),
  getAll: (page = 0, size = 20) => 
    api.get(`/api/v1/jobs?page=${page}&size=${size}`),
}

