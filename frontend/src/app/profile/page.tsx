'use client'

import { useSession } from 'next-auth/react'
import { signOut } from 'next-auth/react'
import { useRouter } from 'next/navigation'
import { useEffect, useState } from 'react'

export const dynamic = 'force-dynamic'

export default function ProfilePage() {
  const { data: session, status } = useSession()
  const router = useRouter()
  const [mounted, setMounted] = useState(false)

  // Vänta på att sessionen laddas klart på klienten
  useEffect(() => {
    setMounted(true)
  }, [])

  if (!mounted || status === 'loading') {
    return (
      <main className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
        <div className="text-center py-12">
          <p className="text-gray-600">Laddar profil...</p>
        </div>
      </main>
    )
  }

  if (!session?.user) {
    return (
      <main className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
        <div className="bg-blue-50 border border-blue-200 text-blue-700 px-4 py-3 rounded-lg text-center">
          <h2 className="font-semibold">Logga in för att se din profil</h2>
          <p className="mt-2 text-sm">Du måste vara inloggad för att se din profilsida.</p>
          <a href="/login" className="text-blue-600 hover:text-blue-700 font-medium mt-2 inline-block">
            Logga in →
          </a>
        </div>
      </main>
    )
  }

  const user = session.user as any

  const handleLogout = async () => {
    await signOut({ callbackUrl: '/' })
    router.push('/')
    router.refresh()
  }

  return (
    <main className="max-w-2xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
      <div className="bg-white rounded-lg shadow p-8">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-gray-900">Din profil</h1>
          <p className="text-gray-600 mt-2">Hantera dina kontoinställningar</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">Namn</h3>
            <p className="text-gray-900">{user.name}</p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">E-post</h3>
            <p className="text-gray-900">{user.email}</p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">Inloggningssätt</h3>
            <p className="text-gray-900">{user.provider || 'E-post/lösenord'}</p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">E-post verifierad</h3>
            <p className="text-gray-900">
              {user.emailVerified ? 'Ja' : 'Nej'}
            </p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">Användar-ID</h3>
            <p className="text-gray-900 text-sm truncate">{user.id}</p>
          </div>
          <div className="md:col-span-2">
            <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-2">Profilbild</h3>
            <div className="flex items-center gap-4">
              {user.image ? (
                <img
                  src={user.image}
                  alt="Profilbild"
                  className="w-24 h-24 rounded-full object-cover"
                />
              ) : (
                <div className="w-24 h-24 rounded-full bg-gray-200 flex items-center justify-center">
                  <span className="text-gray-500 text-xl">👤</span>
                </div>
              )}
              <p className="text-sm text-gray-600">
                Profilbilden hämtas från {user.provider === 'google' ? 'Google' : user.provider === 'github' ? 'GitHub' : 'inte tillgänglig'}.
              </p>
            </div>
          </div>
        </div>

        <div className="mt-8 pt-8 border-t border-gray-200">
          <h3 className="text-sm font-semibold text-gray-500 uppercase tracking-wider mb-4">Åtgärder</h3>
          <div className="flex gap-3">
            <a
              href="/"
              className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg font-medium transition-colors text-center"
            >
              Tillbaka till startsidan
            </a>
            <button
              onClick={handleLogout}
              className="bg-red-600 hover:bg-red-700 text-white px-4 py-2 rounded-lg font-medium transition-colors"
            >
              Logga ut
            </button>
          </div>
        </div>
      </div>
    </main>
  )
}
