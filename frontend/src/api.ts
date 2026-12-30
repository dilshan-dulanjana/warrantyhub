export type ClaimStatus = 'SUBMITTED' | 'IN_REVIEW' | 'APPROVED' | 'REJECTED' | 'CLOSED'

export interface NewClaim {
  customerName: string
  productName: string
  serialNumber: string
  issue: string
}

export interface Claim extends NewClaim {
  id: string
  status: ClaimStatus
  createdAt: string
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, {
    ...init,
    headers: { 'Content-Type': 'application/json' },
  })
  if (!response.ok) {
    // The backend sends RFC 9457 problems; a proxy error page is not JSON.
    const problem = await response.json().catch(() => null)
    throw new Error(problem?.detail ?? `The server answered with an error (${response.status}).`)
  }
  return response.json()
}

export const listClaims = () => request<Claim[]>('/api/claims')

export const submitClaim = (claim: NewClaim) =>
  request<Claim>('/api/claims', { method: 'POST', body: JSON.stringify(claim) })

export const changeStatus = (id: string, status: ClaimStatus) =>
  request<Claim>(`/api/claims/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) })
