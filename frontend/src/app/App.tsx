import { AuthProvider } from './auth/AuthProvider'
import { LoginScreen } from './auth/LoginScreen'
import { UserHeader } from './auth/UserHeader'
import { useAuth } from './auth/auth-context'
import './App.css'

function Content() {
  const auth = useAuth()

  switch (auth.status) {
    case 'loading':
      return null
    case 'anonymous':
      return <LoginScreen />
    case 'authenticated':
      return (
        <>
          <UserHeader user={auth.user} />
          <main className="home">
            <p>Olá, {auth.user.name ?? auth.user.email}.</p>
          </main>
        </>
      )
  }
}

function App() {
  return (
    <AuthProvider>
      <Content />
    </AuthProvider>
  )
}

export default App
