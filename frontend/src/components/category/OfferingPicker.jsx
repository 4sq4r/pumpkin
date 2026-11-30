import { findName, toggle } from '../../utils/collections'
import { formatPrice } from '../../utils/formatPrice'

export function OfferingPicker({ offerings, categories, selectedIds, onChange }) {
  if (offerings.length === 0) return <p className="hint">Созданных услуг пока нет.</p>

  return (
    <ul className="offering-picker">
      {offerings.map((offering) => {
        const currentCategory = findName(categories, offering.categoryId)
        return (
          <li key={offering.id}>
            <label>
              <input
                type="checkbox"
                checked={selectedIds.includes(offering.id)}
                onChange={() => onChange(toggle(selectedIds, offering.id))}
              />
              <span>{offering.name}</span>
              <span className="hint">{formatPrice(offering.price)}</span>
              {currentCategory && <span className="hint">· сейчас в «{currentCategory}», будет перенесена</span>}
            </label>
          </li>
        )
      })}
    </ul>
  )
}
