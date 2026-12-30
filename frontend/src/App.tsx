import { useEffect, useState, type FormEvent } from 'react'
import { changeStatus, listClaims, submitClaim, type Claim, type ClaimStatus, type NewClaim } from './api'

const LABELS: Record<ClaimStatus, string> = {
  SUBMITTED: 'Submitted',
  IN_REVIEW: 'In review',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  CLOSED: 'Closed',
}

const NEXT_STEPS: Record<ClaimStatus, { status: ClaimStatus; label: string }[]> = {
  SUBMITTED: [{ status: 'IN_REVIEW', label: 'Start review' }],
  IN_REVIEW: [
    { status: 'APPROVED', label: 'Approve' },
    { status: 'REJECTED', label: 'Reject' },
  ],
  APPROVED: [{ status: 'CLOSED', label: 'Close' }],
  REJECTED: [{ status: 'CLOSED', label: 'Close' }],
  CLOSED: [],
}

const message = (error: unknown) => (error instanceof Error ? error.message : 'Something went wrong.')

export function App() {
  const [claims, setClaims] = useState<Claim[] | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    listClaims().then(setClaims, (e) => setError(message(e)))
  }, [])

  async function run(action: () => Promise<unknown>) {
    setBusy(true)
    setError('')
    try {
      await action()
      setClaims(await listClaims())
      return true
    } catch (e) {
      setError(message(e))
      return false
    } finally {
      setBusy(false)
    }
  }

  async function onSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = event.currentTarget
    const values = Object.fromEntries(new FormData(form)) as unknown as NewClaim
    if (await run(() => submitClaim(values))) form.reset()
  }

  return (
    <main>
      <h1>WarrantyHub</h1>

      <form onSubmit={onSubmit}>
        <h2>New claim</h2>
        <label>
          Customer
          <input name="customerName" required maxLength={120} />
        </label>
        <label>
          Product
          <input name="productName" required maxLength={120} />
        </label>
        <label>
          Serial number
          <input name="serialNumber" required maxLength={60} />
        </label>
        <label className="wide">
          Issue
          <textarea name="issue" required maxLength={2000} rows={3} />
        </label>
        <button disabled={busy}>Submit claim</button>
      </form>

      {error && <p role="alert">{error}</p>}

      <h2>Latest claims</h2>
      {claims === null && !error && <p>Loading…</p>}
      {claims?.length === 0 && <p>No claims yet. Submit the first one above.</p>}
      <ul>
        {claims?.map((claim) => (
          <li key={claim.id}>
            <div>
              <strong>{claim.productName}</strong> <code>{claim.serialNumber}</code>
              <p>{claim.issue}</p>
              <small>
                {claim.customerName}, {new Date(claim.createdAt).toLocaleString()}
              </small>
            </div>
            <div className="actions">
              <span className={`status ${claim.status}`}>{LABELS[claim.status]}</span>
              {NEXT_STEPS[claim.status].map((step) => (
                <button
                  key={step.status}
                  disabled={busy}
                  onClick={() => run(() => changeStatus(claim.id, step.status))}
                >
                  {step.label}
                </button>
              ))}
            </div>
          </li>
        ))}
      </ul>
    </main>
  )
}
