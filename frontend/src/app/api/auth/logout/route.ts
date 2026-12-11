import { NextResponse } from 'next/server'

export async function POST() {
  // Logout hanteras på klientsidan via NextAuth signOut
  // Denna route kan användas för att rensa server-sidans session om behövs
  return NextResponse.json({ status: 'success', message: 'Utloggad' })
}
