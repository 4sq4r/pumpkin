import { CategoryCard } from '../components/category/CategoryCard'
import { CategoryForm } from '../components/category/CategoryForm'
import { ErrorMessage } from '../components/common/ErrorMessage'
import { useCategories } from '../hooks/useCategories'
import { useOfferings } from '../hooks/useOfferings'

export function CategoriesPage() {
  const { categories, error, loading, create, remove, changePhoto, removePhoto } = useCategories()
  const { offerings, error: offeringsError, reload: reloadOfferings } = useOfferings()

  const createAndRefreshOfferings = async (category) => {
    try {
      await create(category)
    } finally {
      await reloadOfferings()
    }
  }

  return (
    <div className="page">
      <h1>Категории</h1>
      <div className="page-columns">
        <CategoryForm categories={categories} offerings={offerings} onCreate={createAndRefreshOfferings} />
        <section className="list">
          <ErrorMessage error={error ?? offeringsError} />
          {loading && <p>Загрузка…</p>}
          {!loading && categories.length === 0 && <p>Категорий пока нет.</p>}
          {categories.map((category) => (
            <CategoryCard
              key={category.id}
              category={category}
              offerings={offerings.filter((offering) => offering.categoryId === category.id)}
              onDelete={remove}
              onChangePhoto={changePhoto}
              onRemovePhoto={removePhoto}
            />
          ))}
        </section>
      </div>
    </div>
  )
}
