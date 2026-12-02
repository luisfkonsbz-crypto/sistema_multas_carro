package br.edu.ifms.fine_system.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import br.edu.ifms.fine_system.model.Multa;
import br.edu.ifms.fine_system.service.CarroService;
import br.edu.ifms.fine_system.service.InfracaoService;
import br.edu.ifms.fine_system.service.MultaService;

@Controller
public class MultaController {

	@Autowired
	MultaService multaService;

	@Autowired
	InfracaoService infracaoService;

	@Autowired
	CarroService carroService;

	@GetMapping("/multas")
	public ModelAndView ListarMultas() {
		ModelAndView mv = new ModelAndView("ListaMultas");

		mv.addObject("multas", multaService.buscarTodos());
		mv.addObject("infracoes", infracaoService.buscarTodos());
		mv.addObject("carros", carroService.buscarTodos());
		mv.addObject("multa", new Multa());

		return mv;
	}

	@PostMapping("/multas")
	public String SalvarMulta(@ModelAttribute Multa multa) {
		multaService.salvar(multa);
		return "redirect:/multas";
	}

	@GetMapping("/multas/{id}")
	public ModelAndView editar(@PathVariable("id") Long id) {
		ModelAndView modelAndView = new ModelAndView("EditaMultas");
		modelAndView.addObject(multaService.procurar(id));
		modelAndView.addObject("infracoes", infracaoService.buscarTodos());
		modelAndView.addObject("carros", carroService.buscarTodos());
		modelAndView.addObject("multa", multaService.procurar(id));
		return modelAndView;
	}

	@GetMapping("/multas/deletar/{id}")
	public String deletar(@PathVariable("id") Long id) {
		multaService.deletar(id);
		return "redirect:/multas";
	}

	@GetMapping("/multas/pagamento/{id}")
	public String abrirTelaPagamento(@PathVariable("id") Long id, Model model) {
		Multa multa = multaService.procurar(id);
		if (multa == null) {
			return "redirect:/relatorio-multas";
		}
		if (multa.getDataPagamento() == null) {
			multa.setDataPagamento(LocalDate.now());
		}
		model.addAttribute("multa", multa);
		return "pagamento-multa";
	}

	@PostMapping("/multas/pagamento/salvar")
	public String salvarPagamento(@RequestParam("id") Long id, @RequestParam("valorPago") Double valorPago,
			@RequestParam(value = "dataPagamento", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataPagamento) {
		Multa multaAtualizada = multaService.atualizarPagamento(id, valorPago, dataPagamento);
		return "redirect:/relatorio-multas/buscar?placa=" + multaAtualizada.getCarro().getPlaca();
	}
}