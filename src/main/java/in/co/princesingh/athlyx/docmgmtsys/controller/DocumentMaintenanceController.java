package in.co.princesingh.athlyx.docmgmtsys.controller;

import in.co.princesingh.athlyx.docmgmtsys.dto.DocumentStorageHealthResponse;
import in.co.princesingh.athlyx.docmgmtsys.service.DocumentMaintenanceService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/documents/maintenance")
public class DocumentMaintenanceController {

    private final DocumentMaintenanceService
            maintenanceService;

    public DocumentMaintenanceController(
            DocumentMaintenanceService maintenanceService) {

        this.maintenanceService =
                maintenanceService;
    }

    @GetMapping("/storage-health")
    public ResponseEntity<DocumentStorageHealthResponse>
    getStorageHealth() {

        return ResponseEntity.ok(
                maintenanceService.checkStorageHealth()
        );
    }
}