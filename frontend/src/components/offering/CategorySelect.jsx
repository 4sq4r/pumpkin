const WITHOUT_CATEGORY = ''

export function CategorySelect({ categories, value, onChange, disabled = false }) {
  return (
    <select
      value={value ?? WITHOUT_CATEGORY}
      onChange={(event) => onChange(event.target.value || null)}
      disabled={disabled}
    >
      <option value={WITHOUT_CATEGORY}>Без категории</option>
      {categories.map((category) => (
        <option key={category.id} value={category.id}>
          {category.name}
        </option>
      ))}
    </select>
  )
}
