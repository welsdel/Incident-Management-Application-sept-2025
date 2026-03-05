package com.example.projetjava.controller;

import com.example.projetjava.model.Incident;
import com.example.projetjava.repository.IncidentRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class IncidentController {

    /** Logger pour tracer toutes les opérations CRUD */
    private static final Logger logger = LoggerFactory.getLogger(IncidentController.class);

    private final IncidentRepository incidentRepository;
    private final int pageSize;

    /**
     * Injection par constructeur (bonne pratique).
     * pageSize provient de application.yml
     */
    public IncidentController(IncidentRepository incidentRepository,
                              @Value("${app.pagination.page-size:5}") int pageSize) {
        this.incidentRepository = incidentRepository;
        this.pageSize = pageSize;
    }

    /** Map pour le menu Gravité */
    @ModelAttribute("gravites")
    public Map<Integer, String> gravites() {
        Map<Integer, String> m = new LinkedHashMap<>();
        m.put(1, "Mineur"); m.put(2, "Majeur"); m.put(3, "Critique");
        return m;
    }

    /** Map pour le menu Statut */
    @ModelAttribute("statuts")
    public Map<Integer, String> statuts() {
        Map<Integer, String> m = new LinkedHashMap<>();
        m.put(1, "Ouvert"); m.put(2, "En cours"); m.put(3, "Résolu");
        return m;
    }

    /** Page d'accueil */
    @GetMapping("/")
    public String home() {
        return "home";
    }

    /** Page Index (liste + pagination) */
    @GetMapping("/Incidents")
    public String index(@RequestParam(name = "page", defaultValue = "1") int page, Model model) {

        int pageIndex = Math.max(page - 1, 0);

        Pageable pageable = PageRequest.of(pageIndex, pageSize,
                Sort.by(Sort.Direction.DESC, "dateCreation"));

        Page<Incident> incidentsPage = incidentRepository.findAll(pageable);

        // Liste dynamique des numéros de pages
        List<Integer> pageNumbers = new ArrayList<>();
        for (int i = 1; i <= incidentsPage.getTotalPages(); i++) {
            pageNumbers.add(i);
        }

        logger.info("GET /Incidents?page={}", page);

        model.addAttribute("incidents", incidentsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", incidentsPage.getTotalPages());
        model.addAttribute("pageNumbers", pageNumbers);

        return "incidents/index";
    }

    /** Formulaire de création */
    @GetMapping("/Incidents/Create")
    public String create(@RequestParam(defaultValue = "1") int page, Model model) {
        model.addAttribute("incident", new Incident());
        model.addAttribute("page", page);
        logger.info("GET /Incidents/Create?page={}", page);
        return "incidents/create";
    }

    /** Traitement POST (Create) */
    @PostMapping("/Incidents/Create")
    public String store(@RequestParam(defaultValue = "1") int page,
                        @Valid @ModelAttribute("incident") Incident incident,
                        BindingResult bindingResult,
                        RedirectAttributes redirectAttributes,
                        Model model) {

        if (bindingResult.hasErrors()) {
            logger.info("Erreur de validation lors de la création.");
            model.addAttribute("page", page);
            return "incidents/create";
        }

        incidentRepository.save(incident);
        logger.info("Incident créé : {}", incident.getTitre());

        redirectAttributes.addFlashAttribute("success", "Incident créé.");
        return "redirect:/Incidents?page=" + page;
    }

    /** Page Détails */
    @GetMapping("/Incidents/Details/{id}")
    public String details(@PathVariable Long id,
                          @RequestParam(defaultValue = "1") int page,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        Optional<Incident> incidentOpt = incidentRepository.findById(id);

        if (incidentOpt.isEmpty()) {
            logger.info("Incident {} introuvable.", id);
            redirectAttributes.addFlashAttribute("error", "Incident introuvable.");
            return "redirect:/Incidents?page=" + page;
        }

        logger.info("Consultation des détails {}", id);

        model.addAttribute("incident", incidentOpt.get());
        model.addAttribute("page", page);
        return "incidents/details";
    }

    /** Page Edit */
    @GetMapping("/Incidents/Edit/{id}")
    public String edit(@PathVariable Long id, @RequestParam(defaultValue = "1") int page,
                       Model model, RedirectAttributes redirectAttributes) {

        Optional<Incident> incidentOpt = incidentRepository.findById(id);

        if (incidentOpt.isEmpty()) {
            logger.info("Incident {} introuvable.", id);
            redirectAttributes.addFlashAttribute("error", "Incident introuvable.");
            return "redirect:/Incidents?page=" + page;
        }

        logger.info("GET /Incidents/Edit/{}", id);

        model.addAttribute("incident", incidentOpt.get());
        model.addAttribute("page", page);
        return "incidents/edit";
    }

    /** Traitement POST (Update) */
    @PostMapping("/Incidents/Edit/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(defaultValue = "1") int page,
                         @Valid @ModelAttribute("incident") Incident incident,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes,
                         Model model) {

        if (bindingResult.hasErrors()) {
            logger.info("Erreur validation update {}", id);
            model.addAttribute("page", page);
            return "incidents/edit";
        }

        incident.setIncidentId(id);
        incidentRepository.save(incident);
        logger.info("Incident {} modifié.", id);

        redirectAttributes.addFlashAttribute("success", "Incident modifié.");
        return "redirect:/Incidents?page=" + page;
    }

    /** Page de confirmation Delete */
    @GetMapping("/Incidents/Delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam(defaultValue = "1") int page,
                         Model model, RedirectAttributes redirectAttributes) {

        Optional<Incident> incidentOpt = incidentRepository.findById(id);

        if (incidentOpt.isEmpty()) {
            logger.info("Incident {} introuvable.", id);
            redirectAttributes.addFlashAttribute("error", "Incident introuvable.");
            return "redirect:/Incidents?page=" + page;
        }

        logger.info("GET /Incidents/Delete/{}", id);

        model.addAttribute("incident", incidentOpt.get());
        model.addAttribute("page", page);
        return "incidents/delete";
    }

    /** Suppression réelle (POST) */
    @PostMapping("/Incidents/Delete/{id}")
    public String destroy(@PathVariable Long id,
                          @RequestParam(defaultValue = "1") int page,
                          RedirectAttributes redirectAttributes) {

        incidentRepository.deleteById(id);
        logger.info("Incident {} supprimé.", id);

        redirectAttributes.addFlashAttribute("success", "Incident supprimé.");
        return "redirect:/Incidents?page=" + page;
    }
}
