import { describe, expect, it } from 'vitest'
import { cnpj, numeroDe } from './formato'

describe('cnpj', () => {
  it('formata 14 dígitos com a máscara', () => {
    expect(cnpj('12345678000190')).toBe('12.345.678/0001-90')
  })
  it('vazio vira nulo', () => {
    expect(cnpj('')).toBeNull()
  })
})

describe('numeroDe', () => {
  it('entende valor em reais', () => {
    expect(numeroDe('48.000,50')).toBe(48000.5)
  })
  it('texto que não é número vira NaN', () => {
    expect(numeroDe('abc')).toBeNaN()
  })
})
