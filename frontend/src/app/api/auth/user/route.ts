import { NextResponse } from 'next/server'
import { getServerAuthSession } from '@/lib/auth'

export const dynamic = 'force-dynamic'

export async function GET() {
  try {
    const session = await getServerAuthSession()

    const sess = session as any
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
        backendToken: user.backendToken,
      },
    })
  } catch (error: any) {
    return NextResponse.json(
      { error: 'Kunde inte hämta användare' },
      { status: 500 }
    )
  }
}
