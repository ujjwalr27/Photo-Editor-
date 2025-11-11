import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface AuthState {
  token: string | null
  userId: string | null
  email: string | null
  roles: string[]
  setAuth: (token: string, userId: string, email: string, roles: string[]) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      userId: null,
      email: null,
      roles: [],
      setAuth: (token, userId, email, roles) => {
        localStorage.setItem('token', token)
        set({ token, userId, email, roles })
      },
      logout: () => {
        localStorage.removeItem('token')
        set({ token: null, userId: null, email: null, roles: [] })
      },
    }),
    {
      name: 'auth-storage',
    }
  )
)

