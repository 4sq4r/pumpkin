import { fileForm, get, post, put, remove } from './httpClient'

export const listOfferings = () => get('/offerings')

export const createOffering = (offering) => post('/offerings', offering)

export const updateOffering = (id, offering) => put(`/offerings/${id}`, offering)

export const deleteOffering = (id) => remove(`/offerings/${id}`)

export const addOfferingPhoto = (id, file) => post(`/offerings/${id}/photos`, fileForm(file))

export const deleteOfferingPhoto = (id, photoId) => remove(`/offerings/${id}/photos/${photoId}`)

export async function addOfferingPhotos(id, files) {
  for (const file of files) {
    await addOfferingPhoto(id, file)
  }
}

export async function createOfferingWithPhotos(offering, photos) {
  const created = await createOffering(offering)
  await addOfferingPhotos(created.id, photos)
  return created
}
