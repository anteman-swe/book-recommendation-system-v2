import { NextResponse } from 'next/server'
import { getServerAuthSession } from '@/lib/auth'
import axios from 'axios'

const ML_MODULE_URL = process.env.ML_MODULE_URL || 'http://ml_module:8000'

export const dynamic = 'force-dynamic'

export async function GET(request: Request) {
  try {
    const sess: any = await getServerAuthSession()
    const user = sess?.user

    // Använd inloggad användare om tillgänglig, annars default-användare
    const userId = user?.id || '1'

    // ml_module har ingen autentisering, anropa direkt
    const response = await axios.get(
      `${ML_MODULE_URL}/recommendations/${userId}?top_n=10`,
      { timeout: 10000 }
    )

    return NextResponse.json({
      status: 'success',
      recommendations: response.data.recommendations || [],
      userId: response.data.user_id || userId,
    })
  } catch (error: any) {
    return NextResponse.json(
      { error: error.response?.data?.message || 'Kunde inte hämta rekommendationer' },
      { status: error.response?.status || 500 }
    )
  }
}
