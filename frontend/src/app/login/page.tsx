'use client'

import { useState } from 'react'
import { signIn } from 'next-auth/react'
import { useRouter } from 'next/navigation'

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const router = useRouter()

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      const response = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password }),
      })

      const data = await response.json()

      if (response.ok) {
        // Använd NextAuth signIn med credentials
        await signIn('credentials', {
          email,
          password,
          redirect: false,
        })
        router.push('/')
        router.refresh()
      } else {
        setError(data.error || 'Inloggning misslyckades')
      }
    } catch (err: any) {
      setError(err.message || 'Ett fel uppstod')
    } finally {
      setLoading(false)
    }
  }

  const handleOAuthSignIn = (provider: 'google' | 'github') => {
    signIn(provider, { callbackUrl: '/' })
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <div className="w-full max-w-md space-y-8">
        <div className="text-center">
          <h1 className="text-3xl font-bold text-gray-900">Logga in</h1>
          <p className="text-gray-600 mt-2">Välkommen tillbaka till Book Recommender</p>
        </div>

        <form onSubmit={handleSubmit} className="space-y-6 bg-white p-8 rounded-lg shadow">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">E-postadress</label>
            <input
              type="email"
              required
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
              placeholder="namn@example.com"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Lösenord</label>
            <input
              type="password"
              required
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none"
              placeholder="••••••••"
            />
          </div>

          {error && (
            <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg text-sm">
              {error}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 text-white px-4 py-2 rounded-lg font-medium transition-colors"
          >
            {loading ? 'Loggar in...' : 'Logga in'}
          </button>
        </form>

        <div className="relative">
          <div className="absolute inset-0 flex items-center">
            <div className="w-full border-t border-gray-300"></div>
          </div>
          <div className="relative flex justify-center text-xs">
            <span className="bg-white px-2 text-gray-500">Eller fortsätt med</span>
          </div>
        </div>

        <div className="flex gap-3">
          <button
            onClick={() => handleOAuthSignIn('google')}
            className="flex-1 flex items-center justify-center px-4 py-2 border border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors"
          >
            <svg className="w-5 h-5 mr-2" viewBox="0 0 24 24">
              <path
                fill="currentColor"
                d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
              />
              <path
                fill="currentColor"
                d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
              />
              <path
                fill="currentColor"
                d="M5.84 14.25c-.26-.63-.4-1.33-.4-2.09s.14-1.46.4-2.09H2.18v2.09h3.66zm0-5.63c0-.88.14-1.72.4-2.49H2.18v2.49h3.66zm0-5.01V9.25H2.18v2.09h3.66zM12 5.39c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.71h2.84c.87-2.6 3.3-4.46 6.16-4.46z"
              />
              <path
                fill="currentColor"
                d="M12 9.21c-1.79 0-3.28 1.26-3.66 2.93H2.18v2.84h3.66c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09 0-1.13-.14-2.21-.39-3.28h-3.3c-.19.49-.44.95-.74 1.39zm-3.11 4.65c-.8-.66-1.28-1.66-1.28-2.77s.48-2.11 1.28-2.77h3.3c.3-.44.55-.9.74-1.39h3.3c-.38 1.07-.74 2.15-1.04 3.17h-3.66c-.29-.82-.68-1.6-1.04-2.32zm0 5.45c.3-1.02.66-2.11 1.04-3.28h3.66c.36.72.75 1.5 1.04 2.32h-3.66c-.29 1.03-.66 2.11-1.04 3.28zm5.78-4.46c-.22-.61-.35-1.26-.35-1.94s.13-1.33.35-1.94h3.3c-.22.61-.35 1.26-.35 1.94s.13 1.33.35 1.94H7.65zm0-2.83c-.22-.61-.35-1.26-.35-1.94s.13-1.33.35-1.94h3.3c.22.61.35 1.26.35 1.94s-.13 1.33-.35 1.94H7.65zm0 2.83c0 .88-.14 1.72-.4 2.49h3.3c.26-.77.4-1.61.4-2.49s-.14-1.46-.4-2.09H7.65z"
              />
            </svg>
            Google
          </button>
          <button
            onClick={() => handleOAuthSignIn('github')}
            className="flex-1 flex items-center justify-center px-4 py-2 border border-gray-300 rounded-lg text-gray-700 font-medium hover:bg-gray-50 transition-colors"
          >
            GitHub
          </button>
        </div>

        <p className="text-center text-sm text-gray-600">
          Har du inte ett konto?{' '}
          <a href="/register" className="text-blue-600 hover:text-blue-500 font-medium">
            Skapa ett konto
          </a>
        </p>
      </div>
    </div>
  )
}
