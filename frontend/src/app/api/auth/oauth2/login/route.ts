import { NextResponse } from 'next/server'
import axios from 'axios'

const BACKEND_URL = process.env.BACKEND_URL || 'http://backend:8080'

export async function POST(request: Request) {
  try {
    const body = await request.json()
    const { provider, token } = body

    if (!provider || !token) {
      return NextResponse.json(
        { error: 'Provider och token krävs' },
        { status: 400 }
      )
    }

    const response = await axios.post(`${BACKEND_URL}/auth/oauth2/login`, {
      provider,
      token,
    })

    return NextResponse.json(response.data)
  } catch (error: any) {
    return NextResponse.json(
      { error: error.response?.data?.message || 'OAuth2-inloggning misslyckades' },
      { status: error.response?.status || 500 }
    )
  }
}
