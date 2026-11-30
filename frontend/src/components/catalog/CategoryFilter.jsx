export const ALL_CATEGORIES = 'all'

export function CategoryFilter({ categories, selectedId, onChange }) {
  const options = [{ id: ALL_CATEGORIES, name: 'Все' }, ...categories]

  return (
    <div className="chips" role="group" aria-label="Категории">
      {options.map((option) => (
        <button
          key={option.id}
          type="button"
          aria-pressed={option.id === selectedId}
          className={`chip ${option.id === selectedId ? 'active' : ''}`}
          onClick={() => onChange(option.id)}
        >
          {option.name}
        </button>
      ))}
    </div>
  )
}
