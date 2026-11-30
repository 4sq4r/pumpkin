export const withoutIndex = (items, index) => items.filter((_, itemIndex) => itemIndex !== index)

export const toggle = (items, item) => (items.includes(item) ? items.filter((existing) => existing !== item) : [...items, item])

export const findName = (items, id) => items.find((item) => item.id === id)?.name
