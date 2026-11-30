import {
  addOfferingPhotos,
  createOfferingWithPhotos,
  deleteOffering,
  deleteOfferingPhoto,
  listOfferings,
  updateOffering,
} from '../api/offeringsApi'
import { useResource } from './useResource'

const toRequest = ({ categoryId, name, description, price }) => ({ categoryId, name, description, price })

export function useOfferings() {
  const { items, error, loading, reload, runAndReload } = useResource(listOfferings)

  return {
    offerings: items,
    error,
    loading,
    reload,
    create: (offering, photos) => runAndReload(() => createOfferingWithPhotos(offering, photos)),
    changeCategory: (offering, categoryId) =>
      runAndReload(() => updateOffering(offering.id, toRequest({ ...offering, categoryId }))),
    remove: (id) => runAndReload(() => deleteOffering(id)),
    addPhotos: (id, files) => runAndReload(() => addOfferingPhotos(id, files)),
    removePhoto: (id, photoId) => runAndReload(() => deleteOfferingPhoto(id, photoId)),
  }
}
