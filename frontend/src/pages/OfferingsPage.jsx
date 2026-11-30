import { ErrorMessage } from '../components/common/ErrorMessage'
import { OfferingCard } from '../components/offering/OfferingCard'
import { OfferingForm } from '../components/offering/OfferingForm'
import { useCategories } from '../hooks/useCategories'
import { useOfferings } from '../hooks/useOfferings'

export function OfferingsPage() {
  const { categories, error: categoriesError } = useCategories()
  const { offerings, error, loading, create, changeCategory, remove, addPhotos, removePhoto } = useOfferings()

  return (
    <div className="page">
      <h1>Услуги</h1>
      <div className="page-columns">
        <OfferingForm categories={categories} onCreate={create} />
        <section className="list">
          <ErrorMessage error={error ?? categoriesError} />
          {loading && <p>Загрузка…</p>}
          {!loading && offerings.length === 0 && <p>Услуг пока нет.</p>}
          {offerings.map((offering) => (
            <OfferingCard
              key={offering.id}
              offering={offering}
              categories={categories}
              onChangeCategory={changeCategory}
              onDelete={remove}
              onAddPhotos={addPhotos}
              onRemovePhoto={removePhoto}
            />
          ))}
        </section>
      </div>
    </div>
  )
}
