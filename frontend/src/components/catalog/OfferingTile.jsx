import { formatPrice } from '../../utils/formatPrice'

export function OfferingTile({ offering, categoryName }) {
  const [coverPhoto] = offering.photos

  return (
    <article className="tile">
      {coverPhoto ? (
        <img className="tile-cover" src={coverPhoto.url} alt={offering.name} />
      ) : (
        <div className="tile-cover tile-cover-empty">Нет фото</div>
      )}
      <div className="tile-body">
        {categoryName && <span className="hint">{categoryName}</span>}
        <h3>{offering.name}</h3>
        {offering.description && <p className="tile-description">{offering.description}</p>}
        <strong className="tile-price">{formatPrice(offering.price)}</strong>
      </div>
    </article>
  )
}
