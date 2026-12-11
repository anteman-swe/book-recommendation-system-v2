import { NextResponse } from 'next/server'
import axios from 'axios'

const BACKEND_URL = process.env.BACKEND_URL || 'http://backend:8080'

export async function POST(request: Request) {
  try {
    const body = await request.json()
    const { name, email, password } = body

    if (!name || !email || !password) {
      return NextResponse.json(
        { error: 'Namn, e-post och lösenord krävs' },
        { status: 400 }
      )
    }

    const response = await axios.post(`${BACKEND_URL}/auth/register`, {
      name,
      email,
      password,
    })

    const { user, token } = response.data

    return NextResponse.json({
      status: 'success',
      message: 'Användare registrerad',
      user: {
        id: user.id,
        email: user.email,
        name: user.name,
        provider: user.provider,
        avatarUrl: user.avatarUrl,
        emailVerified: user.emailVerified,
      },
      token,
    })
  } catch (error: any) {
    return NextResponse.json(
      { error: error.response?.data?.message || 'Registrering misslyckades' },
      { status: error.response?.status || 500 }
    )
  }
}
