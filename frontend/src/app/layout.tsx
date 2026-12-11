import type { Metadata } from 'next'
import { getServerAuthSession } from '@/lib/auth'
import SessionProviderComponent from '@/components/SessionProvider'
import './globals.css'

export const metadata: Metadata = {
  title: 'Book Recommender',
  description: 'Book recommendation system',
}

export const dynamic = 'force-dynamic'

export default async function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  const session = (await getServerAuthSession()) as any

  return (
    <SessionProviderComponent session={session || null}>
      <html lang="sv">
        <body className="min-h-screen font-sans antialiased">
          {children}
        </body>
      </html>
    </SessionProviderComponent>
  )
}
