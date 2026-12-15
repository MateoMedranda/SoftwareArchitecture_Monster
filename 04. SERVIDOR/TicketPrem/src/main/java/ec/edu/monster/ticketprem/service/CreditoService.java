package ec.edu.monster.ticketprem.service;

import ec.edu.monster.ticketprem.config.TxService;
import ec.edu.monster.ticketprem.dao.AmortizacionDao;
import ec.edu.monster.ticketprem.dao.BancoClienteDao;
import ec.edu.monster.ticketprem.dao.CreditoDao;
import ec.edu.monster.ticketprem.dao.CuentaDao;
import ec.edu.monster.ticketprem.exception.ResourceNotFoundException;
import ec.edu.monster.ticketprem.model.Amortizacion;
import ec.edu.monster.ticketprem.model.BancoCliente;
import ec.edu.monster.ticketprem.model.Credito;
import ec.edu.monster.ticketprem.model.Cuenta;
import ec.edu.monster.ticketprem.web.dto.CreditoResponse;
import ec.edu.monster.ticketprem.web.dto.CuotaAmortizacionResponse;
import ec.edu.monster.ticketprem.web.dto.EvaluacionCreditoResponse;
import ec.edu.monster.ticketprem.web.dto.SimulacionCreditoRequest;
import ec.edu.monster.ticketprem.web.dto.SimulacionCreditoResponse;
import ec.edu.monster.ticketprem.web.dto.SolicitudCreditoRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class CreditoService {

    public static final BigDecimal TASA_ANUAL = new BigDecimal("16.5");
    private static final int PLAZO_MINIMO = 3;
    private static final int PLAZO_MAXIMO = 18;
    private static final BigDecimal MONTO_MINIMO = new BigDecimal("100.00");

    @Inject
    BancoClienteDao bancoClienteDao;

    @Inject
    CuentaDao cuentaDao;

    @Inject
    CreditoDao creditoDao;

    @Inject
    AmortizacionDao amortizacionDao;

    @Inject
    TxService tx;

    public EvaluacionCreditoResponse evaluar(String cedula) {
        BancoCliente cliente = bancoClienteDao.findByCedula(cedula).orElse(null);
        if (cliente == null) {
            return new EvaluacionCreditoResponse(cedula, false, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, 0, "NO_REGISTRADO",
                    List.of("El cliente no registra historial en el core bancario."));
        }

        int edad = Period.between(cliente.getFechaNacimiento().toLocalDate(), LocalDate.now()).getYears();
        BigDecimal saldoTotal = cuentaDao.findByClienteId(cliente.getId()).stream()
                .map(Cuenta::getSaldo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deudaVigente = creditoDao.findVigentesByCliente(cliente.getId()).stream()
                .map(Credito::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal montoMaximo = saldoTotal.multiply(new BigDecimal("0.50"))
                .subtract(deudaVigente)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        List<String> observaciones = new ArrayList<>();
        boolean activo = "ACTIVO".equalsIgnoreCase(cliente.getEstado());
        if (!activo) {
            observaciones.add("El cliente se encuentra inactivo en el core bancario.");
        }
        if (edad < 18) {
            observaciones.add("El cliente es menor de edad.");
        }
        if (edad > 75) {
            observaciones.add("El cliente supera la edad maxima permitida (75 anos).");
        }
        if (montoMaximo.compareTo(MONTO_MINIMO) < 0) {
            observaciones.add("El monto maximo calculado es inferior al minimo de " + MONTO_MINIMO + ".");
        }
        boolean sujeto = activo && edad >= 18 && edad <= 75 && montoMaximo.compareTo(MONTO_MINIMO) >= 0;
        if (sujeto) {
            observaciones.add("Cliente sujeto de credito. Cupo disponible: " + montoMaximo + ".");
        }
        return new EvaluacionCreditoResponse(cedula, sujeto, montoMaximo, saldoTotal, deudaVigente,
                edad, cliente.getEstado(), observaciones);
    }

    public SimulacionCreditoResponse simular(SimulacionCreditoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Los datos de simulacion son obligatorios.");
        }
        return simular(request.monto(), request.plazoMeses());
    }

    public SimulacionCreditoResponse simular(BigDecimal monto, Integer plazoMeses) {
        validarMontoYPlazo(monto, plazoMeses);

        BigDecimal tasaMensual = TASA_ANUAL.divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
        double factor = Math.pow(1 + tasaMensual.doubleValue(), -plazoMeses);
        BigDecimal cuotaFija = monto.multiply(tasaMensual)
                .divide(BigDecimal.ONE.subtract(BigDecimal.valueOf(factor)), 2, RoundingMode.HALF_UP);

        List<CuotaAmortizacionResponse> tabla = new ArrayList<>();
        BigDecimal saldo = monto.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalIntereses = BigDecimal.ZERO;
        BigDecimal totalPagar = BigDecimal.ZERO;

        for (int i = 1; i <= plazoMeses; i++) {
            BigDecimal interes = saldo.multiply(tasaMensual).setScale(2, RoundingMode.HALF_UP);
            BigDecimal capital = cuotaFija.subtract(interes);
            BigDecimal cuota = cuotaFija;
            if (i == plazoMeses) {
                capital = saldo;
                cuota = capital.add(interes).setScale(2, RoundingMode.HALF_UP);
            }
            saldo = saldo.subtract(capital).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            totalIntereses = totalIntereses.add(interes);
            totalPagar = totalPagar.add(cuota);
            tabla.add(new CuotaAmortizacionResponse(i, LocalDateTime.now().plusMonths(i),
                    cuota, interes, capital, saldo));
        }

        return new SimulacionCreditoResponse(monto.setScale(2, RoundingMode.HALF_UP), plazoMeses,
                TASA_ANUAL, tasaMensual, cuotaFija,
                totalIntereses.setScale(2, RoundingMode.HALF_UP),
                totalPagar.setScale(2, RoundingMode.HALF_UP), tabla);
    }

    public CreditoResponse solicitar(SolicitudCreditoRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de credito es obligatoria.");
        }
        return tx.inTransaction(() ->
                guardarCredito(request.cedula(), request.monto(), request.plazoMeses()));
    }

    /**
     * Guarda un credito y su tabla de amortizacion dentro de la transaccion activa.
     */
    public CreditoResponse guardarCredito(String cedula, BigDecimal monto, Integer plazoMeses) {
        validarMontoYPlazo(monto, plazoMeses);
        EvaluacionCreditoResponse evaluacion = evaluar(cedula);
        if (!evaluacion.sujetoCredito()) {
            throw new IllegalArgumentException("El cliente no es sujeto de credito: "
                    + String.join(" ", evaluacion.observaciones()));
        }
        if (monto.compareTo(evaluacion.montoMaximoAprobado()) > 0) {
            throw new IllegalArgumentException("El monto solicitado supera el cupo aprobado de "
                    + evaluacion.montoMaximoAprobado());
        }

        BancoCliente bancoCliente = bancoClienteDao.findByCedula(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente bancario no encontrado: " + cedula));
        SimulacionCreditoResponse simulacion = simular(monto, plazoMeses);

        Credito credito = new Credito();
        credito.setClienteId(bancoCliente.getId());
        credito.setMonto(monto.setScale(2, RoundingMode.HALF_UP));
        credito.setPlazoMeses(plazoMeses);
        credito.setTasaAnual(TASA_ANUAL);
        credito.setFechaAprobacion(LocalDateTime.now());
        credito.setEstado("APROBADO");
        Credito saved = creditoDao.save(credito);

        for (CuotaAmortizacionResponse cuota : simulacion.tablaAmortizacion()) {
            Amortizacion amortizacion = new Amortizacion();
            amortizacion.setCreditoCodigo(saved.getCodigo());
            amortizacion.setNumeroCuota(cuota.numeroCuota());
            amortizacion.setValorCuota(cuota.cuota());
            amortizacion.setFechaPago(cuota.fechaPago());
            amortizacionDao.save(amortizacion);
        }
        return toCreditoResponse(saved, simulacion.tablaAmortizacion());
    }

    public List<CreditoResponse> listarPorCedula(String cedula) {
        BancoCliente bancoCliente = bancoClienteDao.findByCedula(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente bancario no encontrado: " + cedula));
        return creditoDao.findByCliente(bancoCliente.getId()).stream()
                .map(c -> toCreditoResponse(c, amortizacionDao.findByCredito(c.getCodigo()).stream()
                        .map(a -> new CuotaAmortizacionResponse(a.getNumeroCuota(), a.getFechaPago(),
                                a.getValorCuota(), null, null, null))
                        .toList()))
                .toList();
    }

    private CreditoResponse toCreditoResponse(Credito credito, List<CuotaAmortizacionResponse> tabla) {
        return new CreditoResponse(credito.getCodigo(), credito.getClienteId(), credito.getMonto(),
                credito.getPlazoMeses(), credito.getTasaAnual(), credito.getFechaAprobacion(),
                credito.getEstado(), tabla);
    }

    private void validarMontoYPlazo(BigDecimal monto, Integer plazoMeses) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
        if (plazoMeses == null || plazoMeses < PLAZO_MINIMO || plazoMeses > PLAZO_MAXIMO) {
            throw new IllegalArgumentException("El plazo debe estar entre " + PLAZO_MINIMO
                    + " y " + PLAZO_MAXIMO + " meses.");
        }
    }
}
