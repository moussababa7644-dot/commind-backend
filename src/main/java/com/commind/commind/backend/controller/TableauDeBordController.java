package com.commind.commind.backend.controller;

import com.commind.commind.backend.dto.TableauDeBordReponse;
import com.commind.commind.backend.service.TableauDeBordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TableauDeBordController {

    private final TableauDeBordService tableauDeBordService;

    public TableauDeBordController(TableauDeBordService tableauDeBordService) {
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping("/tableau-de-bord")
    public TableauDeBordReponse tableauDeBord() {
        return tableauDeBordService.calculer();
    }
}
