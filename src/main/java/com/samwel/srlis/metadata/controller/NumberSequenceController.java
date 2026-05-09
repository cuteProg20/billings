package com.samwel.srlis.metadata.controller;

import com.samwel.srlis.metadata.dto.NumberSequenceDTO;
import com.samwel.srlis.metadata.entity.NumberSequence;
import com.samwel.srlis.metadata.service.NumberSequenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/metadata/number-sequences")
@RequiredArgsConstructor
public class NumberSequenceController {

    private final NumberSequenceService service;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "sequenceId,asc") String sort,
            @RequestParam(required = false) String search,
            Model model) {

        Sort.Direction direction = sort.contains(",asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = sort.split(",")[0];

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortField));

        Page<NumberSequenceDTO> pageResult = service.getAllPaginated(pageable, search);

        model.addAttribute("page", pageResult);
        model.addAttribute("sort", sort);
        model.addAttribute("searchTerm", search != null ? search : "");
        model.addAttribute("title", "Number Sequences");
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/number-sequences-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("sequence", new NumberSequenceDTO());
        model.addAttribute("sequenceTypes", NumberSequence.SequenceType.values());
        model.addAttribute("categories", NumberSequence.Category.values());
        model.addAttribute("title", "Add Number Sequence");
        model.addAttribute("menuGroup", "SETTINGS");
        return "metadata/number-sequences-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        NumberSequenceDTO dto = service.getNumberSequenceById(id);
        model.addAttribute("sequence", dto);
        model.addAttribute("sequenceTypes", NumberSequence.SequenceType.values());
        model.addAttribute("categories", NumberSequence.Category.values());
        model.addAttribute("title", "Edit Number Sequence");
        return "metadata/number-sequences-form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute NumberSequenceDTO dto) {
        if (dto.getSequenceId() == null) {
            service.createNumberSequence(dto);
        } else {
            service.updateNumberSequence(dto.getSequenceId(), dto);
        }
        return "redirect:/metadata/number-sequences";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.deleteNumberSequence(id);
        return "redirect:/metadata/number-sequences";
    }
}