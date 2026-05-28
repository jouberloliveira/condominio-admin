package br.com.condominial.controller;

import br.com.condominial.domain.ReservaAreaComum;
import br.com.condominial.enums.AreaComum;
import br.com.condominial.enums.StatusReserva;
import br.com.condominial.service.BusinessException;
import br.com.condominial.service.MoradorService;
import br.com.condominial.service.ReservaAreaComumService;
import br.com.condominial.service.UnidadeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservas")
@RequiredArgsConstructor
public class ReservaAreaComumController {

    private final ReservaAreaComumService service;
    private final UnidadeService unidadeService;
    private final MoradorService moradorService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reservas", service.listarTodas());
        return "reserva/list";
    }

    @GetMapping("/novo")
    public String novoForm(Model model) {
        model.addAttribute("reserva", new ReservaAreaComum());
        popularFormModel(model);
        return "reserva/form";
    }

    @GetMapping("/{id}")
    public String visualizar(@PathVariable Long id, Model model) {
        model.addAttribute("reserva", service.buscarPorId(id));
        return "reserva/view";
    }

    @GetMapping("/{id}/editar")
    public String editarForm(@PathVariable Long id, Model model) {
        model.addAttribute("reserva", service.buscarPorId(id));
        popularFormModel(model);
        return "reserva/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute ReservaAreaComum reserva,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            popularFormModel(model);
            return "reserva/form";
        }
        try {
            if (reserva.getUnidade() != null && reserva.getUnidade().getId() != null) {
                reserva.setUnidade(unidadeService.buscarPorId(reserva.getUnidade().getId()));
            }
            if (reserva.getSolicitante() != null && reserva.getSolicitante().getId() != null) {
                reserva.setSolicitante(moradorService.buscarPorId(reserva.getSolicitante().getId()));
            }
            service.salvar(reserva);
            redirectAttrs.addFlashAttribute("sucesso", "Reserva salva com sucesso!");
        } catch (BusinessException e) {
            model.addAttribute("erro", e.getMessage());
            popularFormModel(model);
            return "reserva/form";
        }
        return "redirect:/reservas";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            service.excluir(id);
            redirectAttrs.addFlashAttribute("sucesso", "Reserva excluída com sucesso!");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("erro", "Não foi possível excluir: " + e.getMessage());
        }
        return "redirect:/reservas";
    }

    private void popularFormModel(Model model) {
        model.addAttribute("unidades", unidadeService.listarTodas());
        model.addAttribute("moradores", moradorService.listarTodos());
        model.addAttribute("areas", AreaComum.values());
        model.addAttribute("statusValues", StatusReserva.values());
    }
}
