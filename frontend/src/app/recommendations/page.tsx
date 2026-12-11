import { getServerAuthSession } from '@/lib/auth'

export const dynamic = 'force-dynamic'

export default async function RecommendationsPage() {
  const sess: any = await getServerAuthSession()
  const user = sess?.user || null

  let recommendations: string[] = []
  let error = ''
  let loading = true

  try {
    const response = await fetch('/api/recommendations', {
      cache: 'no-store',
    })

    if (response.ok) {
      const data = await response.json()
      recommendations = data.recommendations || []
    } else {
      error = 'Kunde inte ladda rekommendationer'
    }
  } catch (err: any) {
    error = err.message || 'Ett fel uppstod'
  } finally {
    loading = false
  }

  return (
    <main className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
      <div className="mb-8">
        <h1 className="text-3xl font-bold text-gray-900">Dina rekommendationer</h1>
        {user ? (
          <p className="text-gray-600">
            Hej {user.name}! Här är böcker vi tror du kommer att gilla.
          </p>
        ) : (
          <p className="text-gray-600">
            Här är bokrekommendationer baserat på allmänna trender.
          </p>
        )}
      </div>

      {loading && (
        <div className="text-center py-12">
          <p className="text-gray-600">Laddar rekommendationer...</p>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
          {error}
        </div>
      )}

      {!loading && recommendations.length === 0 && !error && (
        <div className="text-center py-12">
          <p className="text-gray-600">Inga rekommendationer tillgängliga just nu.</p>
        </div>
      )}

      {!loading && recommendations.length > 0 && (
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
          {recommendations.map((bookId, index) => (
            <div key={bookId} className="bg-white rounded-lg shadow overflow-hidden hover:shadow-md transition-shadow">
              <div className="h-48 bg-gray-100 flex items-center justify-center mb-4">
                <span className="text-gray-400 text-sm">📚</span>
              </div>
              <div className="p-4">
                <h3 className="text-lg font-semibold text-gray-900 mb-1">
                  Bok #{index + 1}
                </h3>
                <p className="text-gray-500 text-sm mb-2">ID: {bookId}</p>
                <a
                  href={`/books/${bookId}`}
                  className="text-blue-600 hover:text-blue-700 text-sm font-medium"
                >
                  Visa detaljer →
                </a>
              </div>
            </div>
          ))}
        </div>
      )}
    </main>
  )
}
