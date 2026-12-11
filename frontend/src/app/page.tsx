import { getServerAuthSession } from '@/lib/auth'

export const dynamic = 'force-dynamic'

export default async function HomePage() {
  const sess: any = await getServerAuthSession()
  const user = sess?.user || null

  return (
    <main className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
      <div className="text-center mb-12">
        <h1 className="text-4xl font-bold text-gray-900 mb-4">Book Recommender</h1>
        <p className="text-gray-600 text-lg">
          Upptäck nya böcker baserat på dina preferenser och tidigare läsning.
        </p>
      </div>

      {user ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Personliga rekommendationer</h2>
            <p className="text-gray-600 mb-4">
              Välkommen tillbaka, {user.name}!
            </p>
            <a
              href="/recommendations"
              className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg font-medium transition-colors"
            >
              Se dina rekommendationer →
            </a>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Din profil</h2>
            <p className="text-gray-600 mb-4">
              E-post: {user.email}
            </p>
            <p className="text-gray-600 mb-4">
              Inloggad via: {user.provider || 'E-post/lösenord'}
            </p>
            <a
              href="/profile"
              className="bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg font-medium transition-colors"
            >
              Gå till profil →
            </a>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Bläddra bland böcker</h2>
            <p className="text-gray-600 mb-4">
              Utforska vårt bibliotek av böcker.
            </p>
            <a
              href="/books"
              className="bg-purple-600 hover:bg-purple-700 text-white px-4 py-2 rounded-lg font-medium transition-colors"
            >
              Bläddra böcker →
            </a>
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Välkommen!</h2>
            <p className="text-gray-600 mb-6">
              Skapa ett konto för att få personliga bokrekommendationer baserat på din läsning.
            </p>
            <div className="space-y-3">
              <a
                href="/register"
                className="w-full bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg font-medium transition-colors text-center"
              >
                Skapa konto
              </a>
              <a
                href="/login"
                className="w-full border border-gray-300 hover:border-blue-400 text-gray-700 px-4 py-2 rounded-lg font-medium transition-colors text-center"
              >
                Logga in
              </a>
            </div>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Hur det fungerar</h2>
            <ul className="text-gray-600 space-y-2 text-sm">
              <li className="flex items-start gap-2">
                <span className="text-blue-500">1.</span>
                Registrera dig eller logga in
              </li>
              <li className="flex items-start gap-2">
                <span className="text-blue-500">2.</span>
                Betygsätt böcker du läst
              </li>
              <li className="flex items-start gap-2">
                <span className="text-blue-500">3.</span>
                Få personliga rekommendationer
              </li>
            </ul>
          </div>

          <div className="bg-white rounded-lg shadow p-6">
            <h2 className="text-xl font-semibold mb-4">Inloggningsalternativ</h2>
            <p className="text-gray-600 mb-4">
              Logga in med e-post eller använd OAuth2:
            </p>
            <div className="flex gap-2">
              <a
                href="/api/auth/signin/google"
                className="flex-1 bg-white border border-gray-300 hover:bg-gray-50 text-gray-700 px-4 py-2 rounded-lg font-medium transition-colors text-center text-sm"
              >
                Google
              </a>
              <a
                href="/api/auth/signin/github"
                className="flex-1 bg-white border border-gray-300 hover:bg-gray-50 text-gray-700 px-4 py-2 rounded-lg font-medium transition-colors text-center text-sm"
              >
                GitHub
              </a>
            </div>
          </div>
        </div>
      )}
    </main>
  )
}
