import { notFound } from 'next/navigation'
import { getServerAuthSession } from '@/lib/auth'
import axios from 'axios'

export const dynamic = 'force-dynamic'

const BACKEND_URL = process.env.BACKEND_URL || 'http://backend:8080'

interface Book {
  id: string
  title: string
  author: string
  genre: string
  description: string
}

export default async function BookDetailPage({
  params,
}: { params: { id: string } }) {
  const session = await getServerAuthSession()

  let book: Book | null = null
  let error = ''

  try {
    const sess: any = session
    const user = sess?.user
    const config = user?.backendToken
      ? { headers: { Authorization: `Bearer ${user.backendToken}` } }
      : {}

    const response = await axios.get(
      `${BACKEND_URL}/api/data/books/${params.id}`,
      config
    )

    const b = response.data.book
    book = {
      id: b.bookId || b.id,
      title: b.title,
      author: b.author,
      genre: b.genre,
      description: b.description,
    }
  } catch (err: any) {
    error = err.response?.status === 404 ? 'Bok hittades inte' : err.message || 'Ett fel uppstod'
  }

  if (!book || error) {
    notFound()
  }

  return (
    <main className="max-w-4xl mx-auto py-10 px-4 sm:px-6 lg:px-8">
      <nav className="mb-8">
        <a
          href="/books"
          className="text-blue-600 hover:text-blue-700 text-sm font-medium flex items-center gap-1"
        >
          ← Tillbaka till bibliotek
        </a>
      </nav>

      <div className="bg-white rounded-lg shadow overflow-hidden">
        <div className="h-64 bg-gray-200 flex items-center justify-center">
          <span className="text-6xl">📖</span>
        </div>
        <div className="p-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">{book.title}</h1>
          <p className="text-gray-500 text-lg mb-6">av {book.author}</p>
          {book.genre && (
            <div className="mb-6">
              <span className="inline-block bg-blue-100 text-blue-700 text-xs px-2 py-1 rounded">
                {book.genre}
              </span>
            </div>
          )}
          {book.description && (
            <div className="prose prose-gray max-w-none">
              <h2 className="text-xl font-semibold mb-2">Beskrivning</h2>
              <p className="text-gray-700">{book.description}</p>
            </div>
          )}
          {error && (
            <div className="mt-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg">
              {error}
            </div>
          )}
        </div>
      </div>
    </main>
  )
}
