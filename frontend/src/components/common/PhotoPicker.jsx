const ACCEPTED_TYPES = 'image/jpeg,image/png,image/webp'

export function PhotoPicker({ label, onPick, multiple = false, disabled = false }) {
  const handleChange = (event) => {
    const files = Array.from(event.target.files)
    event.target.value = ''
    if (files.length > 0) onPick(files)
  }

  return (
    <label className={`button ${disabled ? 'button-disabled' : ''}`}>
      {label}
      <input
        type="file"
        accept={ACCEPTED_TYPES}
        multiple={multiple}
        onChange={handleChange}
        disabled={disabled}
        hidden
      />
    </label>
  )
}
