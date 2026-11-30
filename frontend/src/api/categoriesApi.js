import { fileForm, get, post, put, remove } from './httpClient'
import { createOfferingWithPhotos } from './offeringsApi'

export const listCategories = () => get('/categories')

export const createCategory = (category) => post('/categories', category)

export const deleteCategory = (id) => remove(`/categories/${id}`)

export const uploadCategoryPhoto = (id, file) => put(`/categories/${id}/photo`, fileForm(file))

export const deleteCategoryPhoto = (id) => remove(`/categories/${id}/photo`)

export async function createCategoryWithContent({ name, description, offeringIds, photo, newOfferings }) {
  const created = await createCategory({ name, description, offeringIds })
  if (photo) {
    await uploadCategoryPhoto(created.id, photo)
  }
  for (const { photos, ...offering } of newOfferings) {
    await createOfferingWithPhotos({ ...offering, categoryId: created.id }, photos)
  }
  return created
}
