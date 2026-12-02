package br.edu.ifms.fine_system.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifms.fine_system.dtos.ResumoAnoDTO;
import br.edu.ifms.fine_system.dtos.ResumoGeralDTO;
import br.edu.ifms.fine_system.model.Multa;
import br.edu.ifms.fine_system.repository.Multas;

@Service
public class MultaService {

	@Autowired
	private Multas multas;

	public void deletar(Long id) {
		multas.deleteById(id);
	}

	public List<Multa> buscarTodos() {
		return multas.findAll();
	}

	@Transactional
	public Multa salvar(Multa multa) {
		if (multa.getId() != null) {
			Multa existente = multas.findById(multa.getId()).orElse(null);
			if (existente != null) {
				if (multa.getPaga() == null) {
					multa.setPaga(existente.getPaga());
				}
				if (multa.getValorPago() == null || multa.getValorPago() == 0.0) {
					multa.setValorPago(existente.getValorPago());
				}
				if (multa.getDataPagamento() == null) {
					multa.setDataPagamento(existente.getDataPagamento());
				}
			}
		}
		return multas.save(multa);
	}

	public Multa procurar(Long id) {
		return multas.findById(id).orElse(null);
	}

	public List<Multa> buscarPorPlaca(String placa) {
		if (placa == null || placa.isBlank()) {
			return Collections.emptyList();
		}
		return multas.findByCarroPlacaIgnoreCaseOrderByAnoDesc(placa.trim());
	}

	@Transactional
	public Multa atualizarPagamento(Long id, Double valorPago, LocalDate dataPagamento) {
		Multa multa = procurar(id);
		if (multa == null) {
			throw new IllegalArgumentException("Multa não encontrada: " + id);
		}

		double pago = (valorPago != null && valorPago >= 0.0) ? valorPago : 0.0;
		multa.setValorPago(pago);
		multa.setDataPagamento(dataPagamento);

		// Paga se valorPago >= valor da infração; Pendente caso contrário
		boolean quitada = pago >= multa.getValorInfracao();
		multa.setPaga(quitada);

		return multas.save(multa);
	}

	public ResumoGeralDTO calcularResumoGeral(String placa, List<Multa> listaMultas) {
		long totalMultas = listaMultas.size();
		long pagas = listaMultas.stream().filter(m -> Boolean.TRUE.equals(m.getPaga())).count();
		long pendentes = totalMultas - pagas;

		double valorTotal = listaMultas.stream().mapToDouble(Multa::getValorInfracao).sum();
		double valorPago = listaMultas.stream()
				.mapToDouble(m -> m.getValorPago() != null ? m.getValorPago() : 0.0)
				.sum();
		double valorDevido = listaMultas.stream().mapToDouble(Multa::getValorDevido).sum();
		int totalPontos = listaMultas.stream()
				.mapToInt(m -> m.getInfracao() != null ? m.getInfracao().getPontos() : 0)
				.sum();

		return new ResumoGeralDTO(
				placa.toUpperCase(),
				totalMultas,
				pagas,
				pendentes,
				valorTotal,
				valorPago,
				valorDevido,
				totalPontos
		);
	}

	public List<ResumoAnoDTO> calcularResumoPorAno(List<Multa> listaMultas) {
		Map<Integer, List<Multa>> agrupadoPorAno = listaMultas.stream()
				.collect(Collectors.groupingBy(
						m -> parseAno(m.getAno()),
						() -> new TreeMap<>(Comparator.reverseOrder()),
						Collectors.toList()
				));

		List<ResumoAnoDTO> resumos = new ArrayList<>();
		for (Map.Entry<Integer, List<Multa>> entry : agrupadoPorAno.entrySet()) {
			Integer ano = entry.getKey();
			List<Multa> multasDoAno = entry.getValue();

			long quantidade = multasDoAno.size();
			double valorTotal = multasDoAno.stream().mapToDouble(Multa::getValorInfracao).sum();
			double valorPago = multasDoAno.stream()
					.mapToDouble(m -> m.getValorPago() != null ? m.getValorPago() : 0.0)
					.sum();
			double valorDevido = multasDoAno.stream().mapToDouble(Multa::getValorDevido).sum();
			int pontos = multasDoAno.stream()
					.mapToInt(m -> m.getInfracao() != null ? m.getInfracao().getPontos() : 0)
					.sum();

			resumos.add(new ResumoAnoDTO(ano, quantidade, valorTotal, valorPago, valorDevido, pontos));
		}
		return resumos;
	}

	private Integer parseAno(String ano) {
		try {
			return (ano != null && !ano.isBlank()) ? Integer.parseInt(ano.trim()) : 0;
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}