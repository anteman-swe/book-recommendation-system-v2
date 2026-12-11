import { NextResponse } from 'next/server'
import { getServerAuthSession } from '@/lib/auth'

export async function GET() {
  try {
    const sess: any = await getServerAuthSession()

    if (!sess || !sess.user) {
      return NextResponse.json({ error: 'Ej inloggad' }, { status: 401 })
    }

    const user = sess.user

    return NextResponse.json({
      status: 'success',
      user: {
        id: user.id,
        email: user.email,
        name: user.name,
        provider: user.provider,
        avatarUrl: user.image,
        emailVerified: user.emailVerified,
      },
    })
  } catch (error: any) {
    return NextResponse.json(
      { error: 'Kunde inte hämta profil' },
      { status: 500 }
    )
  }
}
