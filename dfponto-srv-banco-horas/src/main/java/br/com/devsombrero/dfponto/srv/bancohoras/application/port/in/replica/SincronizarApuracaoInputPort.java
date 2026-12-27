package br.com.devsombrero.dfponto.srv.bancohoras.application.port.in.replica;

import java.time.LocalDate;

public interface SincronizarApuracaoInputPort {

    void sincronizar(String apuracaoId, String vinculoId, LocalDate data, int saldoMinutos);
}
