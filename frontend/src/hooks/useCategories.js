import {
  createCategoryWithContent,
  deleteCategory,
  deleteCategoryPhoto,
  listCategories,
  uploadCategoryPhoto,
} from '../api/categoriesApi'
import { useResource } from './useResource'

export function useCategories() {
  const { items, error, loading, reload, runAndReload } = useResource(listCategories)

  return {
    categories: items,
    error,
    loading,
    reload,
    create: (category) => runAndReload(() => createCategoryWithContent(category)),
    remove: (id) => runAndReload(() => deleteCategory(id)),
    changePhoto: (id, file) => runAndReload(() => uploadCategoryPhoto(id, file)),
    removePhoto: (id) => runAndReload(() => deleteCategoryPhoto(id)),
  }
}
