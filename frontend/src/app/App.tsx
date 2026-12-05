import { AuthProvider, LoginScreen, UserHeader, useAuth } from '../features/auth'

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
          <main className="page pt-[26px] pb-12">
            <h1>Olá, {auth.user.name ?? auth.user.email}.</h1>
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
