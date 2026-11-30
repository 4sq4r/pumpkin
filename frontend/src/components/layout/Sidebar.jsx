import { Link, NavLink } from 'react-router'

const NAVIGATION = [
  {
    title: 'Управление',
    links: [
      { to: '/management/offerings', label: 'Услуги' },
      { to: '/management/categories', label: 'Категории' },
    ],
  },
]

const linkClassName = ({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`

export function Sidebar() {
  return (
    <aside className="sidebar">
      <Link to="/" className="sidebar-brand">
        Pumpkin
      </Link>
      <nav>
        {NAVIGATION.map((section) => (
          <section key={section.title} className="sidebar-section">
            <h2>{section.title}</h2>
            {section.links.map((link) => (
              <NavLink key={link.to} to={link.to} className={linkClassName}>
                {link.label}
              </NavLink>
            ))}
          </section>
        ))}
      </nav>
    </aside>
  )
}
