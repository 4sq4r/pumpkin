import { useState } from 'react'
import { useAction } from '../../hooks/useAction'
import { withoutIndex } from '../../utils/collections'
import { EMPTY_OFFERING_FIELDS, toOfferingRequest } from '../../utils/offering'
import { ErrorMessage } from '../common/ErrorMessage'
import { FormField } from '../common/FormField'
import { PhotoPicker } from '../common/PhotoPicker'
import { SelectedPhotos } from '../common/SelectedPhotos'
import { CategorySelect } from './CategorySelect'
import { OfferingFields } from './OfferingFields'

export function OfferingForm({ categories, onCreate }) {
  const [fields, setFields] = useState(EMPTY_OFFERING_FIELDS)
  const [categoryId, setCategoryId] = useState(null)
  const [photos, setPhotos] = useState([])
  const { execute, error, pending } = useAction(onCreate)

  const handleSubmit = async (event) => {
    event.preventDefault()
    if (await execute({ ...toOfferingRequest(fields), categoryId }, photos)) {
      setFields(EMPTY_OFFERING_FIELDS)
      setCategoryId(null)
      setPhotos([])
    }
  }

  return (
    <form className="card form" onSubmit={handleSubmit}>
      <h2>Новая услуга</h2>
      <OfferingFields value={fields} onChange={setFields} />
      <FormField label="Категория">
        <CategorySelect categories={categories} value={categoryId} onChange={setCategoryId} />
      </FormField>
      <div className="actions">
        <PhotoPicker label="Выбрать фото" multiple onPick={(files) => setPhotos([...photos, ...files])} />
      </div>
      <SelectedPhotos photos={photos} onRemove={(index) => setPhotos(withoutIndex(photos, index))} />
      <ErrorMessage error={error} />
      <button type="submit" disabled={pending}>
        Создать услугу
      </button>
    </form>
  )
}
