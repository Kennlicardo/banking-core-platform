export interface User { id: string; email: string; fullName: string; role: string }
export interface AuthResponse { accessToken: string; refreshToken: string; tokenType: string; expiresIn: number; user: User }
export interface Account { id: string; accountNumber: string; accountType: string; balance: number; currency: string; status: string; createdAt: string; ownerName: string }
export interface Transaction { id: string; referenceNumber: string; fromAccount: string; toAccount: string; amount: number; currency: string; type: string; status: string; description: string; createdAt: string; processedAt: string }
export interface PagedResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number }
