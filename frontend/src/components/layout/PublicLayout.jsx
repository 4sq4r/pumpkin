import { Outlet } from 'react-router'
import { Header } from './Header'

export function PublicLayout() {
  return (
    <div className="public-layout">
      <Header />
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
