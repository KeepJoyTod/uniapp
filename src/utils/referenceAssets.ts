export const referenceAssets = {
  homeHeroSlides: [
    '/static/reference-assets/home-hero-01.jpg',
    '/static/reference-assets/home-hero-02.jpg',
  ],
  homeMosaicLarge: '/static/reference-assets/home-mosaic-large.jpg',
  homeMosaicSquares: [
    '/static/reference-assets/home-mosaic-square-01.jpg',
    '/static/reference-assets/home-mosaic-square-02.jpg',
    '/static/reference-assets/home-mosaic-square-03.jpg',
    '/static/reference-assets/home-mosaic-square-04.jpg',
  ],
  homeMosaicWides: [
    '/static/reference-assets/home-mosaic-wide-01.jpg',
    '/static/reference-assets/home-mosaic-wide-02.jpg',
  ],
  seasonalHot: [
    '/static/reference-assets/seasonal-hot-01.jpg',
    '/static/reference-assets/seasonal-hot-02.jpg',
  ],
  sectionStrips: [
    '/static/reference-assets/section-strip-01.jpg',
    '/static/reference-assets/section-strip-02.jpg',
  ],
  brandSloganStrip: '/static/reference-assets/brand-slogan-strip.jpg',
  categoryPortraits: [
    '/static/reference-assets/category-portrait-01.jpg',
  ],
  fallbackGalleryThumb: '/static/reference-assets/fallback-gallery-thumb.png',
  loading: '/static/reference-assets/reference-loading.gif',
  sampleCouple: '/static/reference-assets/sample-couple-generated.png',
  sampleFamily: '/static/reference-assets/sample-family-generated.png',
  sampleId: '/static/reference-assets/sample-id-generated.png',
};

export function getReferenceAssetPath(key) {
  const map = {
    'brand-slogan-strip': referenceAssets.brandSloganStrip,
    'category-portrait-01': referenceAssets.categoryPortraits[0],
    'fallback-gallery-thumb': referenceAssets.fallbackGalleryThumb,
    'home-hero-01': referenceAssets.homeHeroSlides[0],
    'home-hero-02': referenceAssets.homeHeroSlides[1],
    'home-mosaic-large': referenceAssets.homeMosaicLarge,
    'home-mosaic-square-01': referenceAssets.homeMosaicSquares[0],
    'home-mosaic-square-02': referenceAssets.homeMosaicSquares[1],
    'home-mosaic-square-03': referenceAssets.homeMosaicSquares[2],
    'home-mosaic-square-04': referenceAssets.homeMosaicSquares[3],
    'home-mosaic-wide-01': referenceAssets.homeMosaicWides[0],
    'home-mosaic-wide-02': referenceAssets.homeMosaicWides[1],
    'reference-loading': referenceAssets.loading,
    'sample-couple': referenceAssets.sampleCouple,
    'sample-family': referenceAssets.sampleFamily,
    'sample-id': referenceAssets.sampleId,
    'seasonal-hot-01': referenceAssets.seasonalHot[0],
    'seasonal-hot-02': referenceAssets.seasonalHot[1],
    'section-strip-01': referenceAssets.sectionStrips[0],
    'section-strip-02': referenceAssets.sectionStrips[1],
  };
  return map[key] || referenceAssets.fallbackGalleryThumb;
}

export function getReferenceAssetList() {
  return Object.entries(referenceAssets).map(([key, path]) => ({
    key,
    path: Array.isArray(path) ? path[0] : path,
  }));
}

export function pickReferenceImage(images, fallbackIndex = 0) {
  if (!images || !images.length) {
    return referenceAssets.fallbackGalleryThumb;
  }
  return images[fallbackIndex % images.length];
}

export default referenceAssets;
