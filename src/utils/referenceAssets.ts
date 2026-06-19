const ASSETS: Record<string, string> = {
  'brand-slogan-strip': '/static/reference-assets/brand-slogan-strip.jpg',
  'category-portrait-01': '/static/reference-assets/category-portrait-01.jpg',
  'fallback-gallery-thumb': '/static/reference-assets/fallback-gallery-thumb.png',
  'home-hero-01': '/static/reference-assets/home-hero-01.jpg',
  'home-hero-02': '/static/reference-assets/home-hero-02.jpg',
  'home-mosaic-large': '/static/reference-assets/home-mosaic-large.jpg',
  'home-mosaic-square-01': '/static/reference-assets/home-mosaic-square-01.jpg',
  'home-mosaic-square-02': '/static/reference-assets/home-mosaic-square-02.jpg',
  'home-mosaic-square-03': '/static/reference-assets/home-mosaic-square-03.jpg',
  'home-mosaic-square-04': '/static/reference-assets/home-mosaic-square-04.jpg',
  'home-mosaic-wide-01': '/static/reference-assets/home-mosaic-wide-01.jpg',
  'home-mosaic-wide-02': '/static/reference-assets/home-mosaic-wide-02.jpg',
  'reference-loading': '/static/reference-assets/reference-loading.gif',
  'sample-couple': '/static/reference-assets/sample-couple-generated.png',
  'sample-family': '/static/reference-assets/sample-family-generated.png',
  'sample-id': '/static/reference-assets/sample-id-generated.png',
  'seasonal-hot-01': '/static/reference-assets/seasonal-hot-01.jpg',
  'seasonal-hot-02': '/static/reference-assets/seasonal-hot-02.jpg',
  'section-strip-01': '/static/reference-assets/section-strip-01.jpg',
  'section-strip-02': '/static/reference-assets/section-strip-02.jpg',
};

export function getReferenceAssetPath(key: string): string {
  return ASSETS[key] || '/static/reference-assets/fallback-gallery-thumb.png';
}

export function getReferenceAssetList(): Array<{ key: string; path: string }> {
  return Object.entries(ASSETS).map(([key, path]) => ({ key, path }));
}
