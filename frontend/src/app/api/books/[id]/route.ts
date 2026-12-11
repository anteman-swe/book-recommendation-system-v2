import { NextResponse } from 'next/server'
import { getServerAuthSession } from '@/lib/auth'
import axios from 'axios'

const BACKEND_URL = process.env.BACKEND_URL || 'http://backend:8080'

export async function GET(
  request: Request,
  { params }: { params: { id: string } }
) {
  try {
    const sess: any = await getServerAuthSession()
    const user = sess?.user
    const config = user?.backendToken
      ? { headers: { Authorization: `Bearer ${user.backendToken}` } }
      : {}

    // Hämta alla böcker och filtrera på bok-id (backend har ingen enskild bok-endpoint ännu)
    const response = await axios.get(`${BACKEND_URL}/api/data/books`, config)
    const book = response.data.find(
      (b: any) => b.bookId === params.id
    )

    if (!book) {
      return NextResponse.json({ error: 'Bok hittades inte' }, { status: 404 })
    }

    return NextResponse.json({
      status: 'success',
      book: {
        id: book.bookId,
        title: book.title,
        author: book.author,
        genre: book.genre,
        description: book.description,
      },
    })
  } catch (error: any) {
    return NextResponse.json(
      { error: error.response?.data?.message || 'Kunde inte hämta bok' },
      { status: error.response?.status || 500 }
    )
  }
}
