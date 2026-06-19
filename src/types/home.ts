export interface Product {
  id: string
  name: string
  price: number
  originalPrice?: number
  image: string
  category: string
  description: string
  sales: number
}

export interface Category {
  id: string
  name: string
  icon: string
}

export interface Store {
  id: string
  name: string
  address: string
  phone: string
  distance?: number
  image: string
}

export interface Banner {
  id: string
  image: string
  link: string
}
