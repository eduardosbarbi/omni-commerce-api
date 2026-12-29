import axios from 'axios'

interface ApiErrorResponse {
  message?: string
}

export function getErrorMessage(error: unknown): string {
  if (axios.isAxiosError<ApiErrorResponse>(error)) {
    return error.response?.data?.message || error.message
  }
  return error instanceof Error ? error.message : 'Something went wrong. Please try again.'
}
