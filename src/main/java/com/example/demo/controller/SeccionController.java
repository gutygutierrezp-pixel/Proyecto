package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Seccion;
import com.example.demo.service.AulaService;
import com.example.demo.service.CursoService;
import com.example.demo.service.DocenteService;
import com.example.demo.service.PeriodoService;
import com.example.demo.service.SeccionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/secciones")
public class SeccionController {

	private final SeccionService seccionS;
	private final CursoService cursoS;
	private final DocenteService docenteS;
	private final AulaService aulaS;
	private final PeriodoService periodoS;

	public SeccionController(SeccionService ss, CursoService cs, DocenteService ds, AulaService as, PeriodoService ps) {
		seccionS = ss;
		cursoS = cs;
		docenteS = ds;
		aulaS = as;
		periodoS = ps;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("secciones", seccionS.listarTodos());
		return "secciones/list";
	}

	@GetMapping("/nuevo")
	public String nuevo(Model model) {
		model.addAttribute("seccion", new Seccion());
		cargarDesplegables(model);
		return "secciones/form";
	}

	@PostMapping("/guardar")
	public String guardar(@Valid @ModelAttribute Seccion seccion, BindingResult result,
			@RequestParam(value = "cursoId", required = false) Long cursoId,
			@RequestParam(value = "periodoId", required = false) Long periodoId,
			@RequestParam(value = "docenteId", required = false) Long docenteId,
			@RequestParam(value = "aulaId", required = false) Long aulaId, Model model, RedirectAttributes flash) {

		if (cursoId != null)
			seccion.setCurso(cursoS.buscarPorId(cursoId));
		if (periodoId != null)
			seccion.setPeriodo(periodoS.buscarPorId(periodoId));
		if (docenteId != null)
			seccion.setDocente(docenteS.buscarPorId(docenteId));
		else
			seccion.setDocente(null);
		if (aulaId != null)
			seccion.setAula(aulaS.buscarPorId(aulaId));
		else
			seccion.setAula(null);

		if (result.hasErrors()) {
			cargarDesplegables(model);
			return "secciones/form";
		}

		try {
			seccionS.guardar(seccion);
			flash.addFlashAttribute("success", "Seccion guardada");
		} catch (RuntimeException e) {
			flash.addFlashAttribute("error", e.getMessage());
		}
		return "redirect:/secciones";
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model) {
		model.addAttribute("seccion", seccionS.buscarPorId(id));
		cargarDesplegables(model);
		return "secciones/form";
	}

	@GetMapping("/eliminar/{id}")
	public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
		try {
			seccionS.eliminar(id);
			flash.addFlashAttribute("success", "Seccion eliminada");
		} catch (Exception e) {
			flash.addFlashAttribute("error", "No se puede eliminar: tiene matriculas");
		}
		return "redirect:/secciones";
	}

	private void cargarDesplegables(Model model) {
		model.addAttribute("cursos", cursoS.listarTodos());
		model.addAttribute("docentes", docenteS.listarTodos());
		model.addAttribute("aulas", aulaS.listarTodos());
		model.addAttribute("periodos", periodoS.listarTodos());
	}
}