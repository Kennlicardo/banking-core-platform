import { createSlice, createAsyncThunk, PayloadAction } from '@reduxjs/toolkit'
import { authService } from '@/services/authService'
import { User } from '@/utils/types'

interface AuthState {
  user: User | null
  token: string | null
  loading: boolean
  error: string | null
}

const token = localStorage.getItem('access_token')
const userStr = localStorage.getItem('user')

const initialState: AuthState = {
  user: userStr ? JSON.parse(userStr) : null,
  token,
  loading: false,
  error: null,
}

export const login = createAsyncThunk(
  'auth/login',
  async ({ email, password }: { email: string; password: string }) => {
    return authService.login(email, password)
  }
)

export const register = createAsyncThunk(
  'auth/register',
  async ({ email, password, fullName }: { email: string; password: string; fullName: string }) => {
    return authService.register(email, password, fullName)
  }
)

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    logout(state) {
      state.user = null
      state.token = null
      localStorage.removeItem('access_token')
      localStorage.removeItem('user')
    },
  },
  extraReducers: builder => {
    const handlePending = (state: AuthState) => { state.loading = true; state.error = null }
    const handleFulfilled = (state: AuthState, action: PayloadAction<import('@/utils/types').AuthResponse>) => {
      state.loading = false
      state.user = action.payload.user
      state.token = action.payload.accessToken
      localStorage.setItem('access_token', action.payload.accessToken)
      localStorage.setItem('user', JSON.stringify(action.payload.user))
    }
    const handleRejected = (state: AuthState, action: PayloadAction<unknown>) => {
      state.loading = false
      state.error = (action.payload as string) ?? 'Authentication failed'
    }
    builder
      .addCase(login.pending, handlePending)
      .addCase(login.fulfilled, handleFulfilled)
      .addCase(login.rejected, handleRejected)
      .addCase(register.pending, handlePending)
      .addCase(register.fulfilled, handleFulfilled)
      .addCase(register.rejected, handleRejected)
  },
})

export const { logout } = authSlice.actions
export default authSlice.reducer
