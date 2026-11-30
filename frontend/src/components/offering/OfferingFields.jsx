import { FormField } from '../common/FormField'

export function OfferingFields({ value, onChange }) {
  const change = (field) => (event) => onChange({ ...value, [field]: event.target.value })

  return (
    <>
      <FormField label="Название">
        <input value={value.name} onChange={change('name')} maxLength={150} required />
      </FormField>
      <FormField label="Описание">
        <textarea value={value.description} onChange={change('description')} maxLength={4000} rows={3} />
      </FormField>
      <FormField label="Цена">
        <input type="number" min="0" step="0.01" value={value.price} onChange={change('price')} required />
      </FormField>
    </>
  )
}
