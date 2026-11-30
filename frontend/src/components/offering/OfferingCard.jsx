import { useAction } from '../../hooks/useAction'
import { formatPrice } from '../../utils/formatPrice'
import { MAX_OFFERING_PHOTOS } from '../../utils/offering'
import { ErrorMessage } from '../common/ErrorMessage'
import { FormField } from '../common/FormField'
import { PhotoPicker } from '../common/PhotoPicker'
import { CategorySelect } from './CategorySelect'

const runOperation = (operation) => operation()

export function OfferingCard({ offering, categories, onChangeCategory, onDelete, onAddPhotos, onRemovePhoto }) {
  const { execute, error, pending } = useAction(runOperation)

  return (
    <article className="card offering-card">
      <header className="card-header">
        <h3>{offering.name}</h3>
        <strong>{formatPrice(offering.price)}</strong>
      </header>
      {offering.description && <p>{offering.description}</p>}
      <FormField label="Категория">
        <CategorySelect
          categories={categories}
          value={offering.categoryId}
          disabled={pending}
          onChange={(categoryId) => execute(() => onChangeCategory(offering, categoryId))}
        />
      </FormField>
      {offering.photos.length > 0 && (
        <ul className="photos">
          {offering.photos.map((photo) => (
            <li key={photo.id}>
              <img className="thumbnail" src={photo.url} alt={offering.name} />
              <button
                type="button"
                className="link"
                disabled={pending}
                onClick={() => execute(() => onRemovePhoto(offering.id, photo.id))}
              >
                Удалить
              </button>
            </li>
          ))}
        </ul>
      )}
      <div className="actions">
        <PhotoPicker
          label="Добавить фото"
          multiple
          disabled={pending || offering.photos.length >= MAX_OFFERING_PHOTOS}
          onPick={(files) => execute(() => onAddPhotos(offering.id, files))}
        />
        <button type="button" className="danger" disabled={pending} onClick={() => execute(() => onDelete(offering.id))}>
          Удалить услугу
        </button>
      </div>
      <ErrorMessage error={error} />
    </article>
  )
}
