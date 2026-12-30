import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'
import { App } from './App'

const claim = {
  id: '1',
  customerName: 'Nimal Perera',
  productName: 'Air Fryer X2',
  serialNumber: 'AF-1001',
  issue: 'Does not heat',
  status: 'SUBMITTED',
  createdAt: '2026-01-01T00:00:00Z',
}

const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), { status })

afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})

test('moves a claim to the next status', async () => {
  const fetchMock = vi
    .fn()
    .mockResolvedValueOnce(json([claim]))
    .mockResolvedValueOnce(json({ ...claim, status: 'IN_REVIEW' }))
    .mockResolvedValueOnce(json([{ ...claim, status: 'IN_REVIEW' }]))
  vi.stubGlobal('fetch', fetchMock)
  render(<App />)

  fireEvent.click(await screen.findByRole('button', { name: 'Start review' }))

  await screen.findByRole('button', { name: 'Approve' })
  expect(fetchMock.mock.calls[1][0]).toBe('/api/claims/1/status')
  expect(fetchMock.mock.calls[1][1].body).toBe('{"status":"IN_REVIEW"}')
})

test('shows the reason when the server refuses', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(json({ detail: 'Database is down' }, 503)))
  render(<App />)

  expect((await screen.findByRole('alert')).textContent).toBe('Database is down')
})
