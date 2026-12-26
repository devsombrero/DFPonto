package br.com.devsombrero.dfponto.srv.ferias.application.usecase.ferias;

import br.com.devsombrero.dfponto.srv.ferias.application.port.out.ferias.FeriasPersistenceOutputPort;
import br.com.devsombrero.dfponto.srv.ferias.domain.exception.EntidadeUnprocessableException;
import br.com.devsombrero.dfponto.srv.ferias.domain.model.Ferias;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class FeriasValidator {

    static final int MAXIMO_PERIODOS = 3;
    static final int DIAS_PERIODO_PRINCIPAL = 14;

    private final FeriasPersistenceOutputPort feriasPersistenceOutputPort;

    public FeriasValidator(final FeriasPersistenceOutputPort feriasPersistenceOutputPort) {
        this.feriasPersistenceOutputPort = feriasPersistenceOutputPort;
    }

    public void validar(Ferias ferias) {
        List<Ferias> outras = feriasPersistenceOutputPort.buscarPorVinculoId(ferias.vinculoId()).stream()
                .filter(Ferias::programada)
                .filter(outra -> !Objects.equals(outra.id(), ferias.id()))
                .toList();
        if (outras.stream().anyMatch(ferias::aquisitivoConflitante)) {
            throw new EntidadeUnprocessableException(
                    "O período aquisitivo informado se sobrepõe a outro período aquisitivo do vínculo");
        }
        if (outras.stream().anyMatch(ferias::sobrepoe)) {
            throw new EntidadeUnprocessableException("O período informado se sobrepõe a outras férias programadas do vínculo");
        }
        List<Ferias> mesmoAquisitivo = outras.stream().filter(ferias::mesmoPeriodoAquisitivo).toList();
        if (mesmoAquisitivo.size() + 1 > MAXIMO_PERIODOS) {
            throw new EntidadeUnprocessableException(
                    "O período aquisitivo permite no máximo " + MAXIMO_PERIODOS + " períodos de férias");
        }
        int consumidos = ferias.diasConsumidos() + mesmoAquisitivo.stream().mapToInt(Ferias::diasConsumidos).sum();
        if (consumidos > Ferias.DIAS_DIREITO) {
            throw new EntidadeUnprocessableException("As férias do período aquisitivo passam de "
                    + Ferias.DIAS_DIREITO + " dias, contando o abono: " + consumidos);
        }
        int abono = ferias.diasAbono() + mesmoAquisitivo.stream().mapToInt(Ferias::diasAbono).sum();
        if (abono > Ferias.ABONO_MAXIMO) {
            throw new EntidadeUnprocessableException(
                    "O abono pecuniário do período aquisitivo passa de " + Ferias.ABONO_MAXIMO + " dias");
        }
        boolean temPrincipal = ferias.dias() >= DIAS_PERIODO_PRINCIPAL
                || mesmoAquisitivo.stream().anyMatch(outra -> outra.dias() >= DIAS_PERIODO_PRINCIPAL);
        boolean semEspacoParaPrincipal = mesmoAquisitivo.size() + 1 == MAXIMO_PERIODOS
                || Ferias.DIAS_DIREITO - consumidos < DIAS_PERIODO_PRINCIPAL;
        if (semEspacoParaPrincipal && !temPrincipal) {
            throw new EntidadeUnprocessableException(
                    "Um dos períodos de férias deve ter pelo menos " + DIAS_PERIODO_PRINCIPAL + " dias");
        }
    }
}
