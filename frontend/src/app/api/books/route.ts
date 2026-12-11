import { NextResponse } from 'next/server'
import { getServerAuthSession } from '@/lib/auth'
import axios from 'axios'

export const dynamic = 'force-dynamic'

const BACKEND_URL = process.env.BACKEND_URL || 'http://backend:8080'

export async function GET() {
  try {
    const sess: any = await getServerAuthSession()
    const user = sess?.user
    const config = user?.backendToken
      ? { headers: { Authorization: `Bearer ${user.backendToken}` } }
      : {}

    const response = await axios.get(`${BACKEND_URL}/api/data/books`, config)

    // Formatera svar för frontend
    const books = response.data.map((book: any) => ({
      id: book.bookId,
      title: book.title,
      author: book.author,
      genre: book.genre,
      description: book.description,
    }))

    return NextResponse.json({ status: 'success', books })
  } catch (error: any) {
    return NextResponse.json(
      { error: error.response?.data?.message || 'Kunde inte hämta böcker' },
      { status: error.response?.status || 500 }
    )
  }
}
