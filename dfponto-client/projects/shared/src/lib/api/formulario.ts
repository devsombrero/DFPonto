/** Remove textos vazios e nulos, inclusive em objetos aninhados, antes de enviar à API. */
export function semVazios<T>(valor: T): T {
  if (Array.isArray(valor)) {
    return valor.map((item) => semVazios(item)) as T;
  }
  if (valor instanceof Date) {
    return valor;
  }
  if (valor && typeof valor === 'object') {
    const limpo: Record<string, unknown> = {};
    for (const [chave, item] of Object.entries(valor)) {
      const filho = semVazios(item);
      const objetoVazio =
        filho &&
        typeof filho === 'object' &&
        !Array.isArray(filho) &&
        !(filho instanceof Date) &&
        Object.keys(filho).length === 0;
      if (filho !== '' && filho !== null && filho !== undefined && !objetoVazio) {
        limpo[chave] = filho;
      }
    }
    return limpo as T;
  }
  return typeof valor === 'string' ? (valor.trim() as T) : valor;
}

/** Converte uma data do datepicker para `yyyy-MM-dd`, sem fuso. */
export function dataIso(data: Date | string | null | undefined): string | undefined {
  if (!data) {
    return undefined;
  }
  if (typeof data === 'string') {
    return data.substring(0, 10);
  }
  const mes = String(data.getMonth() + 1).padStart(2, '0');
  const dia = String(data.getDate()).padStart(2, '0');
  return `${data.getFullYear()}-${mes}-${dia}`;
}

/** Converte `yyyy-MM-dd` da API para Date local, sem deslocar o dia pelo fuso. */
export function dataLocal(iso: string | null | undefined): Date | null {
  if (!iso) {
    return null;
  }
  const [ano, mes, dia] = iso.substring(0, 10).split('-').map(Number);
  return new Date(ano, mes - 1, dia);
}
