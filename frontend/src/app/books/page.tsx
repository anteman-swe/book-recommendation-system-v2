import { getServerAuthSession } from '@/lib/auth'

export const dynamic = 'force-dynamic'

interface Book {
  id: string
  title: string
  author: string
  genre: string
  description: string
}

export default async function BooksPage() {
  const session = await getServerAuthSession()

  // Hämta böcker från Next.js API route
  let books: Book[] = []
  let error = ''

  try {
    const sess: any = session
    const user = sess?.user
    const response = await fetch(`${process.env.NEXT_PUBLIC_API_URL || ''}/api/books`, {
      headers: {
        ...(user?.backendToken
          ? { Authorization: `Bearer ${user.backendToken}` }
          : {}),
      },
      cache: 'no-store',
    })

    if (response.ok) {
      const data = await response.json()
      books = data.books || []
    } else {
      error = 'Kunde inte ladda böcker'
    }
  } catch (err: any) {
    error = err.message || 'Ett fel uppstod'
  }

  return (
    <main className="max-w-7xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
      <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">Bibliotek</h1>
          <p className="text-gray-600">{books.length} böcker tillgängliga</p>
        </div>

        {!session && (
          <a
            href="/login"
            className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg font-medium transition-colors"
          >
            Logga in för personliga rekommendationer
          </a>
        )}
      </div>

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg mb-6">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        {books.map((book) => (
          <div key={book.id} className="bg-white rounded-lg shadow overflow-hidden hover:shadow-md transition-shadow">
            <div className="h-48 bg-gray-100 flex items-center justify-center mb-4">
              <span className="text-gray-400 text-sm">📚</span>
            </div>
            <div className="p-4">
              <h3 className="text-lg font-semibold text-gray-900 mb-1">{book.title}</h3>
              <p className="text-gray-500 text-sm mb-2">{book.author}</p>
              {book.genre && (
                <span className="inline-block bg-blue-100 text-blue-700 text-xs px-2 py-1 rounded mb-2">
                  {book.genre}
                </span>
              )}
              <a
                href={`/books/${book.id}`}
                className="text-blue-600 hover:text-blue-700 text-sm font-medium"
              >
                            Visa detaljer →
              </a>
            </div>
          </div>
        ))}
      </div>

      {books.length === 0 && !error && (
        <div className="text-center py-12">
          <p className="text-gray-600">Inga böcker hittades.</p>
        </div>
      )}
    </main>
  )
}
