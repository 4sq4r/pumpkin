import { useState } from 'react'
import { ALL_CATEGORIES, CategoryFilter } from '../components/catalog/CategoryFilter'
import { OfferingTile } from '../components/catalog/OfferingTile'
import { ErrorMessage } from '../components/common/ErrorMessage'
import { useCategories } from '../hooks/useCategories'
import { useOfferings } from '../hooks/useOfferings'
import { findName } from '../utils/collections'

export function HomePage() {
  const { categories } = useCategories()
  const { offerings, error, loading } = useOfferings()
  const [categoryId, setCategoryId] = useState(ALL_CATEGORIES)

  const visibleOfferings =
    categoryId === ALL_CATEGORIES ? offerings : offerings.filter((offering) => offering.categoryId === categoryId)

  return (
    <div className="page">
      <h1>Все услуги</h1>
      <CategoryFilter categories={categories} selectedId={categoryId} onChange={setCategoryId} />
      <ErrorMessage error={error} />
      {loading && <p>Загрузка…</p>}
      {!loading && visibleOfferings.length === 0 && <p>Здесь пока нет услуг.</p>}
      <div className="tiles">
        {visibleOfferings.map((offering) => (
          <OfferingTile key={offering.id} offering={offering} categoryName={findName(categories, offering.categoryId)} />
        ))}
      </div>
    </div>
  )
}
