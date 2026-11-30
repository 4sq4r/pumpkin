export function SelectedPhotos({ photos, onRemove }) {
  if (photos.length === 0) return null

  return (
    <ul className="selected-photos">
      {photos.map((photo, index) => (
        <li key={`${photo.name}-${photo.lastModified}-${index}`}>
          <span>{photo.name}</span>
          <button type="button" className="link" onClick={() => onRemove(index)}>
            Убрать
          </button>
        </li>
      ))}
    </ul>
  )
}
