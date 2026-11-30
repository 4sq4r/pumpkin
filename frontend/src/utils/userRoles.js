export const USER_ROLES = [
  { id: 'CLIENT', label: 'Клиент', description: 'Находите мастеров и записывайтесь на услуги.' },
  { id: 'PROVIDER', label: 'Мастер', description: 'Размещайте свои услуги и принимайте клиентов.' },
]

export const findRole = (roleId) => USER_ROLES.find((role) => role.id === roleId)
