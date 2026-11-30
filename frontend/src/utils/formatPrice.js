const PRICE_FORMAT = new Intl.NumberFormat(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export const formatPrice = (price) => PRICE_FORMAT.format(price)
