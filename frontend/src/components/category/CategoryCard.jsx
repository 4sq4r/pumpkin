import { useAction } from '../../hooks/useAction'
import { ErrorMessage } from '../common/ErrorMessage'
import { PhotoPicker } from '../common/PhotoPicker'

const runOperation = (operation) => operation()

export function CategoryCard({ category, offerings, onDelete, onChangePhoto, onRemovePhoto }) {
  const { execute, error, pending } = useAction(runOperation)

  return (
    <article className="card category-card">
      <div className="category-card-body">
        {category.photoUrl ? (
          <img className="thumbnail" src={category.photoUrl} alt={category.name} />
        ) : (
          <div className="thumbnail thumbnail-empty">Нет фото</div>
        )}
        <div>
          <h3>{category.name}</h3>
          {category.description && <p>{category.description}</p>}
          <p className="hint">
            {offerings.length === 0
              ? 'Услуг нет'
              : `Услуги: ${offerings.map((offering) => offering.name).join(', ')}`}
          </p>
        </div>
      </div>
      <div className="actions">
        <PhotoPicker
          label={category.photoUrl ? 'Заменить фото' : 'Добавить фото'}
          disabled={pending}
          onPick={([file]) => execute(() => onChangePhoto(category.id, file))}
        />
        {category.photoUrl && (
          <button type="button" disabled={pending} onClick={() => execute(() => onRemovePhoto(category.id))}>
            Удалить фото
          </button>
        )}
        <button type="button" className="danger" disabled={pending} onClick={() => execute(() => onDelete(category.id))}>
          Удалить категорию
        </button>
      </div>
      <ErrorMessage error={error} />
    </article>
  )
}
