package br.edu.ifms.fine_system.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import br.edu.ifms.fine_system.model.Multa;
import br.edu.ifms.fine_system.service.MultaService;

@Controller
@RequestMapping("/relatorio-multas")
public class RelatorioController {

	@Autowired
	private MultaService multaService;

	@GetMapping
	public String abrirTelaConsulta() {
		return "relatorio-multas";
	}

	@GetMapping("/buscar")
	public String buscarPorPlaca(@RequestParam("placa") String placa, Model model) {
		String placaLimpa = placa.trim().toUpperCase();
		List<Multa> multas = multaService.buscarPorPlaca(placaLimpa);

		model.addAttribute("placaBuscada", placaLimpa);
		model.addAttribute("multas", multas);

		if (!multas.isEmpty()) {
			model.addAttribute("resumoGeral", multaService.calcularResumoGeral(placaLimpa, multas));
			model.addAttribute("resumosPorAno", multaService.calcularResumoPorAno(multas));
		}

		return "relatorio-multas";
	}
}