package com.medicare.services;

import com.medicare.entities.Pagamento;
import com.medicare.repositories.PagamentoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PagamentoService {

    @Autowired
    private PagamentoRepository repository;

    public Pagamento registrarPagamento(Long pagamentoId, BigDecimal valorRecebido, String formaPagamento) {
        Optional<Pagamento> obj = repository.findById(pagamentoId);
        if (obj.isPresent()) {
            Pagamento pagamento = obj.get();
            pagamento.setValorRecebido(valorRecebido);
            pagamento.setFormaPagamento(formaPagamento);
            pagamento.setStatus("PAGO");
            pagamento.setDataPagamento(LocalDateTime.now());
            return repository.save(pagamento);
        }
        throw new IllegalArgumentException("Registro de pagamento não encontrado.");
    }

    public List<Pagamento> listarTodos() {
        return repository.findAll();
    }

    public BigDecimal calcularFaturamentoTotal() {
        List<Pagamento> pagos = repository.findByStatus("PAGO");
        return pagos.stream()
                .map(Pagamento::getValorRecebido)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
