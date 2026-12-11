import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import {
  cnpj, data, dataCurta, dataHora, deCampoDataHora, diaPorExtenso, haQuanto, hoje, local,
  moeda, moedaCurta, numeroDe, paraCampoDataHora, paraDataLocal, paraLocalDate,
  primeiroNome, somenteDigitos, telefone, valorParaCampo,
} from './formato'

// O Intl do pt-BR coloca um espaço "não separável" (U+00A0) entre "R$" e o número.
// Trocamos por espaço comum para o teste não depender desse detalhe invisível.
const normaliza = (texto: string | null) => texto?.replace(/\u00a0/g, ' ')

describe('somenteDigitos', () => {
  it('remove a máscara', () => {
    expect(somenteDigitos('12.345.678/0001-90')).toBe('12345678000190')
  })
  it('texto sem números vira vazio', () => {
    expect(somenteDigitos('abc')).toBe('')
  })
  it('vazio continua vazio', () => {
    expect(somenteDigitos('')).toBe('')
  })
})

describe('cnpj', () => {
  it('formata 14 dígitos com a máscara', () => {
    expect(cnpj('12345678000190')).toBe('12.345.678/0001-90')
  })
  it('aceita valor que já está com máscara', () => {
    expect(cnpj('12.345.678/0001-90')).toBe('12.345.678/0001-90')
  })
  it('formata parcialmente enquanto o usuário digita', () => {
    expect(cnpj('12')).toBe('12')
    expect(cnpj('123')).toBe('12.3')
    expect(cnpj('12345678')).toBe('12.345.678')
    expect(cnpj('123456789')).toBe('12.345.678/9')
  })
  it('ignora o que passar de 14 dígitos', () => {
    expect(cnpj('1234567800019099')).toBe('12.345.678/0001-90')
  })
  it('vazio, nulo e indefinido viram nulo', () => {
    expect(cnpj('')).toBeNull()
    expect(cnpj(null)).toBeNull()
    expect(cnpj(undefined)).toBeNull()
  })
  it('texto sem números devolve texto vazio (não nulo)', () => {
    // Comportamento atual: difere do "vazio vira nulo" acima.
    expect(cnpj('abc')).toBe('')
  })
})

describe('telefone', () => {
  it('celular com 11 dígitos', () => {
    expect(telefone('11992013456')).toBe('(11) 99201-3456')
  })
  it('fixo com 10 dígitos', () => {
    expect(telefone('1132104455')).toBe('(11) 3210-4455')
  })
  it('aceita número que já está formatado', () => {
    expect(telefone('(11) 99201-3456')).toBe('(11) 99201-3456')
  })
  it('outros tamanhos passam como vieram', () => {
    expect(telefone('123')).toBe('123')
    expect(telefone('+55 11 99201-3456')).toBe('+55 11 99201-3456')
  })
  it('vazio e nulo viram nulo', () => {
    expect(telefone('')).toBeNull()
    expect(telefone(null)).toBeNull()
  })
})

describe('moeda', () => {
  it('formata em reais', () => {
    expect(normaliza(moeda(1234.5))).toBe('R$ 1.234,50')
  })
  it('zero é um valor válido, não vira nulo', () => {
    expect(normaliza(moeda(0))).toBe('R$ 0,00')
  })
  it('nulo e indefinido viram nulo', () => {
    expect(moeda(null)).toBeNull()
    expect(moeda(undefined)).toBeNull()
  })
})

describe('moedaCurta', () => {
  it('abaixo de mil mostra o valor', () => {
    expect(moedaCurta(500)).toBe('R$ 500')
  })
  it('milhares usam k', () => {
    expect(moedaCurta(35000)).toBe('R$ 35k')
    expect(moedaCurta(1500)).toBe('R$ 1,5k')
  })
  it('milhões usam mi', () => {
    expect(moedaCurta(1200000)).toBe('R$ 1,2 mi')
  })
  it('nulo e indefinido viram nulo', () => {
    expect(moedaCurta(null)).toBeNull()
    expect(moedaCurta(undefined)).toBeNull()
  })
})

describe('data e dataCurta', () => {
  it('data converte AAAA-MM-DD em DD/MM/AAAA', () => {
    expect(data('2026-12-09')).toBe('09/12/2026')
  })
  it('data ignora a parte da hora', () => {
    expect(data('2026-12-09T10:00:00')).toBe('09/12/2026')
  })
  it('dataCurta mostra só dia e mês', () => {
    expect(dataCurta('2026-12-09')).toBe('09/12')
  })
  it('vazio e nulo viram nulo', () => {
    expect(data('')).toBeNull()
    expect(data(null)).toBeNull()
    expect(dataCurta(undefined)).toBeNull()
  })
})

describe('dataHora', () => {
  it('vazio e nulo viram nulo', () => {
    expect(dataHora('')).toBeNull()
    expect(dataHora(null)).toBeNull()
  })
})

describe('paraDataLocal e paraLocalDate', () => {
  it('paraDataLocal cria a data à meia-noite local, sem trocar o dia', () => {
    const d = paraDataLocal('2026-12-09')
    expect(d.getFullYear()).toBe(2026)
    expect(d.getMonth()).toBe(11) // dezembro (janeiro é 0)
    expect(d.getDate()).toBe(9)
  })
  it('paraLocalDate completa mês e dia com zero à esquerda', () => {
    expect(paraLocalDate(new Date(2026, 0, 5))).toBe('2026-01-05')
  })
  it('ida e volta devolve o mesmo valor', () => {
    expect(paraLocalDate(paraDataLocal('2026-03-31'))).toBe('2026-03-31')
  })
})

describe('diaPorExtenso', () => {
  it('escreve o dia da semana, o dia e o mês', () => {
    expect(diaPorExtenso('2026-10-27')).toBe('terça-feira, 27 de outubro')
  })
})

describe('hoje e haQuanto (com relógio fixo)', () => {
  // Relógio congelado em 09/12/2026 às 12h, para o resultado não mudar com o dia da execução.
  const agora = new Date(2026, 11, 9, 12, 0, 0)
  const atras = (segundos: number) => new Date(agora.getTime() - segundos * 1000).toISOString()

  beforeEach(() => {
    vi.useFakeTimers()
    vi.setSystemTime(agora)
  })
  afterEach(() => {
    vi.useRealTimers()
  })

  it('hoje devolve a data local atual', () => {
    expect(hoje()).toBe('2026-12-09')
  })
  it('hoje desloca em dias, para frente e para trás', () => {
    expect(hoje(1)).toBe('2026-12-10')
    expect(hoje(-9)).toBe('2026-11-30')
    expect(hoje(23)).toBe('2027-01-01')
  })

  it('haQuanto: menos de um minuto é "agora"', () => {
    expect(haQuanto(atras(30))).toBe('agora')
  })
  it('haQuanto: minutos, horas e dias', () => {
    expect(haQuanto(atras(5 * 60))).toBe('há 5 minutos')
    expect(haQuanto(atras(2 * 3600))).toBe('há 2 horas')
    expect(haQuanto(atras(3 * 86400))).toBe('há 3 dias')
  })
  it('haQuanto: um dia atrás é "ontem"', () => {
    expect(haQuanto(atras(86400))).toBe('ontem')
  })
  it('haQuanto: vazio e nulo viram nulo', () => {
    expect(haQuanto(null)).toBeNull()
    expect(haQuanto(undefined)).toBeNull()
    expect(haQuanto('')).toBeNull()
  })
})

describe('local', () => {
  it('cidade e estado', () => {
    expect(local('São Paulo', 'SP')).toBe('São Paulo/SP')
  })
  it('só cidade ou só estado', () => {
    expect(local('São Paulo', null)).toBe('São Paulo')
    expect(local(null, 'SP')).toBe('SP')
  })
  it('nada informado vira nulo', () => {
    expect(local(null, null)).toBeNull()
    expect(local('', '')).toBeNull()
  })
})

describe('primeiroNome', () => {
  it('pega só a primeira palavra', () => {
    expect(primeiroNome('Matteo Caetano')).toBe('Matteo')
  })
  it('ignora espaços sobrando', () => {
    expect(primeiroNome('  Ana   Maria ')).toBe('Ana')
  })
  it('nulo e indefinido viram nulo', () => {
    expect(primeiroNome(null)).toBeNull()
    expect(primeiroNome(undefined)).toBeNull()
  })
  it('texto vazio devolve texto vazio (não nulo)', () => {
    // Comportamento atual: difere do caso nulo acima.
    expect(primeiroNome('')).toBe('')
  })
})

describe('numeroDe', () => {
  it('entende valor em reais', () => {
    expect(numeroDe('48.000,50')).toBe(48000.5)
  })
  it('entende milhar sem centavos', () => {
    expect(numeroDe('48.000')).toBe(48000)
  })
  it('entende ponto como decimal', () => {
    expect(numeroDe('48000.5')).toBe(48000.5)
    expect(numeroDe('1.5')).toBe(1.5)
  })
  it('entende vírgula decimal e o prefixo R$', () => {
    expect(numeroDe('12,5')).toBe(12.5)
    expect(numeroDe('R$ 1.234,56')).toBe(1234.56)
  })
  it('vazio ou só espaços vira nulo', () => {
    expect(numeroDe('')).toBeNull()
    expect(numeroDe('   ')).toBeNull()
  })
  it('texto que não é número vira NaN', () => {
    expect(numeroDe('abc')).toBeNaN()
  })
  it('número negativo não é aceito e vira NaN', () => {
    expect(numeroDe('-50')).toBeNaN()
  })
  it('"1.500" é lido como mil e quinhentos, não como 1,5', () => {
    // Ambiguidade conhecida: ponto seguido de 3 dígitos é tratado como milhar.
    expect(numeroDe('1.500')).toBe(1500)
  })
})

describe('valorParaCampo', () => {
  it('formata com milhar e duas casas', () => {
    expect(valorParaCampo(48000.5)).toBe('48.000,50')
  })
  it('zero vira 0,00', () => {
    expect(valorParaCampo(0)).toBe('0,00')
  })
  it('nulo e indefinido viram texto vazio', () => {
    expect(valorParaCampo(null)).toBe('')
    expect(valorParaCampo(undefined)).toBe('')
  })
})

describe('paraCampoDataHora e deCampoDataHora', () => {
  it('ida e volta devolve o mesmo valor do campo', () => {
    const iso = deCampoDataHora('2026-12-09T14:30')
    expect(iso).not.toBeNull()
    expect(paraCampoDataHora(iso)).toBe('2026-12-09T14:30')
  })
  it('deCampoDataHora: vazio vira nulo', () => {
    expect(deCampoDataHora('')).toBeNull()
  })
  it('paraCampoDataHora: vazio e nulo viram texto vazio', () => {
    expect(paraCampoDataHora(null)).toBe('')
    expect(paraCampoDataHora(undefined)).toBe('')
    expect(paraCampoDataHora('')).toBe('')
  })
})