import { withoutIndex } from '../../utils/collections'
import { EMPTY_OFFERING_FIELDS } from '../../utils/offering'
import { PhotoPicker } from '../common/PhotoPicker'
import { SelectedPhotos } from '../common/SelectedPhotos'
import { OfferingFields } from '../offering/OfferingFields'

const newItem = () => ({ key: crypto.randomUUID(), fields: EMPTY_OFFERING_FIELDS, photos: [] })

export function NewOfferingsEditor({ items, onChange }) {
  const update = (index, changes) =>
    onChange(items.map((item, itemIndex) => (itemIndex === index ? { ...item, ...changes } : item)))

  return (
    <div className="new-offerings">
      {items.map((item, index) => (
        <fieldset key={item.key} className="card nested">
          <legend>Новая услуга {index + 1}</legend>
          <OfferingFields value={item.fields} onChange={(fields) => update(index, { fields })} />
          <div className="actions">
            <PhotoPicker
              label="Выбрать фото"
              multiple
              onPick={(files) => update(index, { photos: [...item.photos, ...files] })}
            />
            <button type="button" className="danger" onClick={() => onChange(withoutIndex(items, index))}>
              Убрать услугу
            </button>
          </div>
          <SelectedPhotos
            photos={item.photos}
            onRemove={(photoIndex) => update(index, { photos: withoutIndex(item.photos, photoIndex) })}
          />
        </fieldset>
      ))}
      <button type="button" onClick={() => onChange([...items, newItem()])}>
        + Новая услуга
      </button>
    </div>
  )
}
