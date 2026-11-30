export const MAX_OFFERING_PHOTOS = 10

export const EMPTY_OFFERING_FIELDS = { name: '', description: '', price: '' }

export const toOfferingRequest = ({ name, description, price }) => ({ name, description, price: Number(price) })
