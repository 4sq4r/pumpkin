import { useState } from 'react'
import { useAction } from '../../hooks/useAction'
import { toOfferingRequest } from '../../utils/offering'
import { ErrorMessage } from '../common/ErrorMessage'
import { FormField } from '../common/FormField'
import { PhotoPicker } from '../common/PhotoPicker'
import { SelectedPhotos } from '../common/SelectedPhotos'
import { NewOfferingsEditor } from './NewOfferingsEditor'
import { OfferingPicker } from './OfferingPicker'

const EMPTY_CATEGORY = { name: '', description: '' }

export function CategoryForm({ categories, offerings, onCreate }) {
  const [category, setCategory] = useState(EMPTY_CATEGORY)
  const [photo, setPhoto] = useState(null)
  const [offeringIds, setOfferingIds] = useState([])
  const [newOfferings, setNewOfferings] = useState([])
  const { execute, error, pending } = useAction(onCreate)

  const change = (field) => (event) => setCategory({ ...category, [field]: event.target.value })

  const reset = () => {
    setCategory(EMPTY_CATEGORY)
    setPhoto(null)
    setOfferingIds([])
    setNewOfferings([])
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const succeeded = await execute({
      ...category,
      photo,
      offeringIds,
      newOfferings: newOfferings.map(({ fields, photos }) => ({ ...toOfferingRequest(fields), photos })),
    })
    if (succeeded) reset()
  }

  return (
    <form className="card form" onSubmit={handleSubmit}>
      <h2>Новая категория</h2>
      <FormField label="Название">
        <input value={category.name} onChange={change('name')} maxLength={100} required />
      </FormField>
      <FormField label="Описание">
        <textarea value={category.description} onChange={change('description')} maxLength={2000} rows={3} />
      </FormField>
      <div className="actions">
        <PhotoPicker label={photo ? 'Заменить фото' : 'Выбрать фото'} onPick={([file]) => setPhoto(file)} />
      </div>
      <SelectedPhotos photos={photo ? [photo] : []} onRemove={() => setPhoto(null)} />

      <h3>Услуги из созданных</h3>
      <OfferingPicker
        offerings={offerings}
        categories={categories}
        selectedIds={offeringIds}
        onChange={setOfferingIds}
      />

      <h3>Новые услуги</h3>
      <NewOfferingsEditor items={newOfferings} onChange={setNewOfferings} />

      <ErrorMessage error={error} />
      <button type="submit" disabled={pending}>
        Создать категорию
      </button>
    </form>
  )
}
