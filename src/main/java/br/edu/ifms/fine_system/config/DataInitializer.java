package br.edu.ifms.fine_system.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import br.edu.ifms.fine_system.model.Carro;
import br.edu.ifms.fine_system.model.Infracao;
import br.edu.ifms.fine_system.model.Multa;
import br.edu.ifms.fine_system.repository.Carros;
import br.edu.ifms.fine_system.repository.Infracoes;
import br.edu.ifms.fine_system.repository.Multas;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
	private Carros carros;

	@Autowired
	private Infracoes infracoes;

	@Autowired
	private Multas multas;

	@Override
	public void run(String... args) {
		if (carros.count() > 0) {
			return;
		}

		// 2 Carros
		Carro c1 = carros.save(new Carro(null, null, "ABC1234", null));
		Carro c2 = carros.save(new Carro(null, null, "XYZ9876", null));

		// 3 Infrações
		Infracao i1 = infracoes.save(new Infracao(null, "Excesso de velocidade", 5, 293.47));
		Infracao i2 = infracoes.save(new Infracao(null, "Avanço de sinal", 7, 195.23));
		Infracao i3 = infracoes.save(new Infracao(null, "Estacionamento irregular", 4, 130.16));

		// 5 Multas (mix de Pagas e Pendentes)
		Multa m1 = new Multa(null, c1, "2024", "Corumbá", i1, true, 293.47, LocalDate.of(2024, 6, 15));
		Multa m2 = new Multa(null, c1, "2025", "Campo Grande", i2, false, 0.0, null);
		Multa m3 = new Multa(null, c1, "2025", "Dourados", i3, false, 50.0, LocalDate.of(2025, 3, 10));
		Multa m4 = new Multa(null, c2, "2024", "Corumbá", i2, true, 195.23, LocalDate.of(2024, 11, 20));
		Multa m5 = new Multa(null, c2, "2025", "Campo Grande", i1, false, 0.0, null);

		multas.saveAll(List.of(m1, m2, m3, m4, m5));
	}
}